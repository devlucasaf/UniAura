package erp.uniaura.services.web.concorrencia;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusMatricula;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.ProfessorCriado;
import erp.uniaura.suporte.CriadorDeCenario.TurmaCriada;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@TesteDeIntegracao
class ConcorrenciaIntegracaoTest {

    private static final int DISPUTANTES = 6;

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDaSecretaria;

    // --- CRIA A API E UM USUÁRIO SECRETARIA ANTES DE CADA TESTE ---
    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);
        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
    }

    // --- LARGA TODAS AS TAREFAS AO MESMO TEMPO E DEVOLVE AS RESPOSTAS NA ORDEM EM QUE FORAM CRIADAS ---
    private List<ResponseEntity<Map<String, Object>>> emParalelo(List<Callable<ResponseEntity<Map<String, Object>>>> tarefas) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tarefas.size());
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<ResponseEntity<Map<String, Object>>>> futuros = new ArrayList<>();

        try {
            for (Callable<ResponseEntity<Map<String, Object>>> tarefa : tarefas) {
                futuros.add(pool.submit(() -> {
                    largada.await();
                    return tarefa.call();
                }));
            }

            largada.countDown();

            List<ResponseEntity<Map<String, Object>>> respostas = new ArrayList<>();

            for (Future<ResponseEntity<Map<String, Object>>> futuro : futuros) {
                respostas.add(futuro.get());
            }

            return respostas;
        } finally {
            pool.shutdownNow();
        }
    }

    // --- CONTA QUANTAS RESPOSTAS TIVERAM O STATUS INFORMADO ---
    private long contar(List<ResponseEntity<Map<String, Object>>> respostas, HttpStatus status) {
        return respostas.stream().filter(resposta -> resposta.getStatusCode().value() == status.value()).count();
    }

    // --- UMA MENSALIDADE NÃO PODE SER PAGA DUAS VEZES EM DISPUTA ---
    @Test
    void mensalidadeNaoEhPagaDuasVezes() throws Exception {
        AlunoCriado aluno = cenario.criarAluno();
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);
        String tokenDoFinanceiro = api.entrar(cenario.criarUsuario(TipoUsuario.FINANCEIRO).email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> criada = api.post("cadastrarMensalidade", Map.of(
                "alunoUid", aluno.alunoUid(), "competencia",
                "2026-03",
                "valor", new BigDecimal("500.00"),
                "vencimento", LocalDate.now().plusDays(10).toString(),
                "status", StatusMensalidade.PENDENTE.name(),
                "descricao", "Mensalidade de teste"), tokenDoFinanceiro);

        Long mensalidadeUid = ((Number) criada.getBody().get("uid")).longValue();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.post("registrarPagamentoDaMensalidade", Map.of(
                    "uid", mensalidadeUid,
                    "formaPagamento", "PIX"),
                    tokenDoAluno));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), "só um pagamento pode passar");
        Assertions.assertEquals(DISPUTANTES - 1, contar(respostas, HttpStatus.UNPROCESSABLE_ENTITY));
        Assertions.assertEquals(1L, cenario.consultar(
                "select count(p) from Pagamento p where p.mensalidade.uid = ?1", Long.class, mensalidadeUid));
    }

    // --- A TURMA NÃO PODE ULTRAPASSAR O NÚMERO DE VAGAS EM MATRÍCULAS SIMULTÂNEAS ---
    @Test
    void turmaNaoPassaDaCapacidade() throws Exception {
        ProfessorCriado professor = cenario.criarProfessor();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 2, true);

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            AlunoCriado aluno = cenario.criarAluno();

            tarefas.add(() -> api.post("matricularAluno", Map.of(
                    "alunoUid", aluno.alunoUid(),
                    "turmaUid", turma.turmaUid()),
                    tokenDaSecretaria));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(2, contar(respostas, HttpStatus.OK), "a turma tem 2 vagas");
        Assertions.assertEquals(DISPUTANTES - 2, contar(respostas, HttpStatus.UNPROCESSABLE_ENTITY));
        Assertions.assertEquals(2L, cenario.consultar(
                "select count(m) from Matricula m where m.turma.uid = ?1 and m.status = ?2",
                Long.class, turma.turmaUid(), StatusMatricula.ATIVA));
    }

    // --- O MESMO ALUNO NÃO PODE FICAR COM DUAS MATRÍCULAS ATIVAS NO PERÍODO ---
    @Test
    void mesmoAlunoNaoFicaComDuasMatriculasAtivasNoPeriodo() throws Exception {
        ProfessorCriado professor = cenario.criarProfessor();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        AlunoCriado aluno = cenario.criarAluno();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.post("matricularAluno", Map.of(
                    "alunoUid", aluno.alunoUid(),
                    "turmaUid", turma.turmaUid()),
                    tokenDaSecretaria));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK));
        Assertions.assertEquals(1L, cenario.consultar(
                "select count(m) from Matricula m where m.aluno.uid = ?1 and m.status = ?2",
                Long.class, aluno.alunoUid(), StatusMatricula.ATIVA));
    }

    // --- UM EXEMPLAR NÃO PODE SER EMPRESTADO PARA DOIS USUÁRIOS AO MESMO TEMPO ---
    @Test
    void exemplarNaoEhEmprestadoParaDoisUsuarios() throws Exception {
        String tokenDoBibliotecario = api.entrar(cenario.criarUsuario(TipoUsuario.BIBLIOTECARIO).email(), CriadorDeCenario.SENHA);
        Long exemplarUid = cenario.criarExemplarDisponivel();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            AlunoCriado aluno = cenario.criarAluno();

            tarefas.add(() -> api.post("registrarEmprestimo", Map.of(
                    "usuarioUid", aluno.usuarioUid(),
                    "exemplarUid", exemplarUid),
                    tokenDoBibliotecario));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), "um exemplar só pode estar com uma pessoa");
        Assertions.assertEquals(1L, cenario.consultar("select count(e) from Emprestimo e where e.exemplar.uid = ?1",
                Long.class, exemplarUid));
    }

    // --- RESERVAS SIMULTÂNEAS RECEBEM POSIÇÕES DISTINTAS NA FILA ---
    @Test
    void reservasSimultaneasRecebemPosicoesDistintasNaFila() throws Exception {
        String tokenDoBibliotecario = api.entrar(cenario.criarUsuario(TipoUsuario.BIBLIOTECARIO).email(), CriadorDeCenario.SENHA);
        Long exemplarUid = cenario.criarExemplarDisponivel();
        Long livroUid = cenario.consultar("select e.livro.uid from Exemplar e where e.uid = ?1", Long.class, exemplarUid);

        Assertions.assertEquals(HttpStatus.OK, api.post("registrarEmprestimo", Map.of(
                "usuarioUid", cenario.criarAluno().usuarioUid(),
                "exemplarUid", exemplarUid), tokenDoBibliotecario).getStatusCode());

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            String token = api.entrar(cenario.criarAluno().email(), CriadorDeCenario.SENHA);

            tarefas.add(() -> api.post("reservarLivro", Map.of("livroUid", livroUid), token));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(DISPUTANTES, contar(respostas, HttpStatus.OK));

        Set<Integer> posicoes = new HashSet<>();

        for (ResponseEntity<Map<String, Object>> resposta : respostas) {
            posicoes.add(((Number) resposta.getBody().get("posicaoFila")).intValue());
        }

        Assertions.assertEquals(DISPUTANTES, posicoes.size(), "duas reservas não podem ter a mesma posição: " + posicoes);
    }

    // --- O EVENTO NÃO PODE ULTRAPASSAR O NÚMERO DE VAGAS EM INSCRIÇÕES SIMULTÂNEAS ---
    @Test
    void eventoNaoPassaDoNumeroDeVagas() throws Exception {
        ResponseEntity<Map<String, Object>> criado = api.post("cadastrarEventoAcademico", Map.of(
                "titulo", "Palestra de teste",
                "dataInicio", LocalDate.now().plusDays(10).toString(), "tipo", "EVENTO",
                "publico", true,
                "vagas", 1),
                tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.OK, criado.getStatusCode());

        Long eventoUid = ((Number) criado.getBody().get("uid")).longValue();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            String token = api.entrar(cenario.criarAluno().email(), CriadorDeCenario.SENHA);

            tarefas.add(() -> api.post("inscreverEmEvento", Map.of("eventoUid", eventoUid), token));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), "o evento tem 1 vaga");
        Assertions.assertEquals(1L, cenario.consultar("select count(i) from InscricaoEvento i where i.evento.uid = ?1",
                Long.class, eventoUid));
    }
}
