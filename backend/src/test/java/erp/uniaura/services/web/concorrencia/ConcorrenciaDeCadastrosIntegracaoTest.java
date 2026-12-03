package erp.uniaura.services.web.concorrencia;

import erp.uniaura.TesteDeIntegracao;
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

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// --- FASE 2.2 (SEGUNDA PARTE): ANÁLISES, ENTREGAS E CADASTROS ÚNICOS DISPUTADOS POR VÁRIAS REQUISIÇÕES AO MESMO TEMPO ---
@TesteDeIntegracao
class ConcorrenciaDeCadastrosIntegracaoTest {

    private static final int DISPUTANTES = 6;
    private static final byte[] PDF = "%PDF-1.4 conteudo".getBytes(StandardCharsets.UTF_8);

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoCoordenador;
    private String tokenDaSecretaria;

    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
    }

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

    private long contar(List<ResponseEntity<Map<String, Object>>> respostas, HttpStatus status) {
        return respostas.stream().filter(resposta -> resposta.getStatusCode().value() == status.value()).count();
    }

    // --- QUANDO NENHUMA PASSA, O MAIS ÚTIL É VER O QUE O SERVIDOR RESPONDEU ---
    private String corpos(List<ResponseEntity<Map<String, Object>>> respostas) {
        StringBuilder texto = new StringBuilder();

        for (ResponseEntity<Map<String, Object>> resposta : respostas) {
            texto.append(resposta.getStatusCode().value()).append(' ').append(resposta.getBody()).append(" | ");
        }

        return texto.toString();
    }

    // --- NENHUMA DAS RESPOSTAS PODE SER ERRO DE SERVIDOR: DUPLICIDADE TEM QUE SAIR COMO RECUSA DE NEGÓCIO (422), NÃO COMO VIOLAÇÃO DO BANCO (500) ---
    private void assertSemErroDeServidor(List<ResponseEntity<Map<String, Object>>> respostas) {
        for (ResponseEntity<Map<String, Object>> resposta : respostas) {
            Assertions.assertFalse(resposta.getStatusCode().is5xxServerError(), "veio erro de servidor: " + resposta.getBody());
        }
    }

    // =============== HORAS DE ESTÁGIO ===============

    @Test
    void relatorioDeEstagioAprovadoDuasVezesNaoSomaAsHorasDuasVezes() throws Exception {
        AlunoCriado aluno = cenario.criarAluno();
        ProfessorCriado orientador = cenario.criarProfessor();

        ResponseEntity<Map<String, Object>> estagio = api.post("abrirEstagio", Map.of(
                "alunoUid", aluno.alunoUid(), "empresaConcedente", "Empresa de Teste Ltda", "supervisorEmpresa", "Supervisor",
                "professorOrientadorUid", orientador.professorUid(), "dataInicio", LocalDate.now().minusDays(10).toString(),
                "dataFimPrevista", LocalDate.now().plusMonths(6).toString(), "cargaHorariaTotal", 300), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, estagio.getStatusCode());

        Long estagioUid = ((Number) estagio.getBody().get("uid")).longValue();

        ResponseEntity<Map<String, Object>> relatorio = api.postMultipart("enviarRelatorioDeEstagio", Map.of(
                "estagioUid", estagioUid, "periodoReferencia", "2026-03", "horasRegistradas", 40,
                "descricaoAtividades", "Atividades do período"), api.entrar(aluno.email(), CriadorDeCenario.SENHA));

        Assertions.assertEquals(HttpStatus.OK, relatorio.getStatusCode());

        Long relatorioUid = ((Number) relatorio.getBody().get("uid")).longValue();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.post("analisarRelatorioDeEstagio", Map.of("relatorioUid", relatorioUid, "status", "APROVADO"), tokenDoCoordenador));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), "só uma análise pode passar");
        Assertions.assertEquals(40, cenario.consultar("select e.cargaHorariaCumprida from Estagio e where e.uid = ?1", Integer.class, estagioUid),
                "as 40 horas só podem ser somadas uma vez");
    }

    // =============== ENTREGA DE ATIVIDADE ===============

    @Test
    void primeiraEntregaSimultaneaDoMesmoAlunoGeraUmaLinhaSoESemErroDeServidor() throws Exception {
        ProfessorCriado professor = cenario.criarProfessor();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        AlunoCriado aluno = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, api.post("matricularAluno",
                Map.of("alunoUid", aluno.alunoUid(), "turmaUid", turma.turmaUid()), tokenDaSecretaria).getStatusCode());

        String tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> atividade = api.post("cadastrarAtividade", Map.of(
                "turmaDisciplinaUid", turma.turmaDisciplinaUid(), "titulo", "Trabalho", "tipo", "TRABALHO",
                "dataEntrega", LocalDateTime.now().plusDays(7).toString(), "valorMaximo", 10), tokenDoProfessor);

        Long atividadeUid = ((Number) atividade.getBody().get("uid")).longValue();

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.postMultipartComArquivo("entregarAtividade", Map.of("atividadeUid", atividadeUid),
                    "arquivo", "trabalho.pdf", PDF, tokenDoAluno));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        assertSemErroDeServidor(respostas);
        Assertions.assertEquals(1L, cenario.consultar("select count(e) from EntregaAtividade e where e.atividade.uid = ?1 and e.aluno.uid = ?2",
                Long.class, atividadeUid, aluno.alunoUid()));
    }

    // =============== PLANO DE ENSINO ===============

    @Test
    void turmaDisciplinaNaoGanhaDoisPlanosDeEnsino() throws Exception {
        ProfessorCriado professor = cenario.criarProfessor();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.post("cadastrarPlanoDeEnsino", Map.of(
                    "turmaDisciplinaUid", turma.turmaDisciplinaUid(),
                    "ementa", "Ementa com mais de vinte caracteres para a validação.",
                    "objetivos", "Objetivos da disciplina, com tamanho suficiente para a validação.",
                    "conteudoProgramatico", "Conteúdo programático, com tamanho suficiente para a validação.",
                    "criteriosAvaliacao", "Provas e trabalhos, com tamanho suficiente para a validação.",
                    "bibliografiaBasica", "Livro básico, com tamanho suficiente para a validação."), tokenDoCoordenador));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        assertSemErroDeServidor(respostas);
        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), corpos(respostas));
        Assertions.assertEquals(1L, cenario.consultar("select count(p) from PlanoEnsino p where p.turmaDisciplina.uid = ?1", Long.class,
                turma.turmaDisciplinaUid()));
    }

    // =============== CÓDIGOS E ISBN ÚNICOS ===============

    @Test
    void mesmoCodigoDeTurmaNaoEhCadastradoDuasVezes() throws Exception {
        TurmaCriada base = cenario.criarTurmaComDisciplina(cenario.criarProfessor(), 30, true);
        Long cursoUid = cenario.consultar("select t.curso.uid from Turma t where t.uid = ?1", Long.class, base.turmaUid());
        String codigo = "C" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.post("cadastrarTurma", Map.of(
                    "codigo", codigo, "cursoUid", cursoUid, "turno", "NOITE", "periodoLetivo", "2099/9",
                    "serie", "1º semestre", "capacidadeMaxima", 30), tokenDoCoordenador));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        assertSemErroDeServidor(respostas);
        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), corpos(respostas));
        Assertions.assertEquals(1L, cenario.consultar("select count(t) from Turma t where t.codigo = ?1", Long.class, codigo));
    }

    @Test
    void mesmoIsbnNaoEhCadastradoDuasVezes() throws Exception {
        String tokenDoBibliotecario = api.entrar(cenario.criarUsuario(TipoUsuario.BIBLIOTECARIO).email(), CriadorDeCenario.SENHA);
        String isbn = "ISBN-" + UUID.randomUUID().toString().substring(0, 12);

        List<Callable<ResponseEntity<Map<String, Object>>>> tarefas = new ArrayList<>();

        for (int i = 0; i < DISPUTANTES; i++) {
            tarefas.add(() -> api.postMultipart("cadastrarLivro", Map.of("isbn", isbn, "titulo", "Livro", "autor", "Autor"), tokenDoBibliotecario));
        }

        List<ResponseEntity<Map<String, Object>>> respostas = emParalelo(tarefas);

        assertSemErroDeServidor(respostas);
        Assertions.assertEquals(1, contar(respostas, HttpStatus.OK), corpos(respostas));
        Assertions.assertEquals(1L, cenario.consultar("select count(l) from Livro l where l.isbn = ?1", Long.class, isbn));
    }
}
