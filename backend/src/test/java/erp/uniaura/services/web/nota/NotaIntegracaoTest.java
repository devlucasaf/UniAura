package erp.uniaura.services.web.nota;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoNotificacao;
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
import java.util.HashMap;
import java.util.Map;

@TesteDeIntegracao
class NotaIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private ProfessorCriado professor;
    private String tokenDoProfessor;
    private TurmaCriada turma;
    private AlunoCriado aluno;

    // --- MONTA O CENÁRIO COM PROFESSOR, TURMA E ALUNO MATRICULADO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        professor = cenario.criarProfessor();
        tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);
        turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        aluno = cenario.criarAluno();

        // --- O ALUNO ENTRA NA TURMA PELO FLUXO REAL (A SECRETARIA MATRICULA) ---
        String tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.OK, api.post("matricularAluno",
                Map.of("alunoUid", aluno.alunoUid(), "turmaUid", turma.turmaUid()), tokenDaSecretaria).getStatusCode());
    }

    // --- MONTA O CORPO DE UM PEDIDO DE LANÇAMENTO DE NOTA ---
    private Map<String, Object> pedidoDeNota(AlunoCriado paraAluno, String valor, String peso) {
        Map<String, Object> pedido = new HashMap<>();

        pedido.put("alunoUid", paraAluno.alunoUid());
        pedido.put("turmaDisciplinaUid", turma.turmaDisciplinaUid());
        pedido.put("periodoAvaliacao", "BIMESTRE_1");
        pedido.put("tipoAvaliacao", "PROVA");
        pedido.put("valor", new BigDecimal(valor));

        if (peso != null) {
            pedido.put("peso", new BigDecimal(peso));
        }

        return pedido;
    }

    // --- CONTA AS NOTAS LANÇADAS PARA O ALUNO ---
    private Long notasDoAluno(AlunoCriado doAluno) {
        return cenario.consultar("select count(n) from Nota n where n.aluno.uid = ?1", Long.class, doAluno.alunoUid());
    }

    // --- PROFESSOR DA DISCIPLINA LANÇA NOTA E O ALUNO É NOTIFICADO ---
    @Test
    void professorDaDisciplinaLancaNotaEAlunoEhNotificado() {
        ResponseEntity<Map<String, Object>> resposta = api.post("lancarNota",
                pedidoDeNota(aluno, "8.50", "2.00"), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertEquals(1L, notasDoAluno(aluno));

        Long notificacoes = cenario.consultar("select count(n) from Notificacao n where n.usuario.uid = ?1 and n.tipo = ?2",
                Long.class, aluno.usuarioUid(),
                TipoNotificacao.ACADEMICO);

        Assertions.assertEquals(1L, notificacoes);
    }

    // --- SEM INFORMAR PESO, A GRAVAÇÃO USA PESO UM ---
    @Test
    void semInformarPesoAGravacaoUsaPesoUm() {
        Assertions.assertEquals(HttpStatus.OK, api.post("lancarNota",
                pedidoDeNota(aluno, "7.00", null), tokenDoProfessor).getStatusCode());

        BigDecimal peso = cenario.consultar("select n.peso from Nota n where n.aluno.uid = ?1", BigDecimal.class, aluno.alunoUid());

        Assertions.assertEquals(0, BigDecimal.ONE.compareTo(peso));
    }

    // --- PROFESSOR DE OUTRA DISCIPLINA NÃO LANÇA NOTA ---
    @Test
    void professorDeOutraDisciplinaNaoLancaNota() {
        ProfessorCriado outro = cenario.criarProfessor();
        String tokenDoOutro = api.entrar(outro.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> resposta = api.post("lancarNota",
                pedidoDeNota(aluno, "8.00", null), tokenDoOutro);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        Assertions.assertEquals(0L, notasDoAluno(aluno));
    }

    // --- ALUNO NÃO LANÇA NOTA ---
    @Test
    void alunoNaoLancaNota() {
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, api.post("lancarNota",
                pedidoDeNota(aluno, "10.00", null), tokenDoAluno).getStatusCode());
        Assertions.assertEquals(0L, notasDoAluno(aluno));
    }

    // --- NOTA ACIMA DE DEZ É RECUSADA ---
    @Test
    void notaAcimaDeDezEhRecusada() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("lancarNota", pedidoDeNota(aluno, "10.01", null), tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(0L, notasDoAluno(aluno));
    }

    // --- NOTA NEGATIVA É RECUSADA ---
    @Test
    void notaNegativaEhRecusada() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("lancarNota", pedidoDeNota(aluno, "-0.01", null), tokenDoProfessor).getStatusCode());
    }

    // --- NOTA DEZ É ACEITA ---
    @Test
    void notaDezEhAceita() {
        Assertions.assertEquals(HttpStatus.OK, api.post("lancarNota",
                pedidoDeNota(aluno, "10.00", null), tokenDoProfessor).getStatusCode());
    }

    // --- COMPORTAMENTO ATUAL QUE A FASE 3.3 VAI MUDAR ---
    @Test
    void notaParaAlunoNaoMatriculadoAindaEhAceita() {
        AlunoCriado forasteiro = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, api.post("lancarNota", pedidoDeNota(forasteiro, "5.00", null),
                tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(1L, notasDoAluno(forasteiro));
    }

    // --- NÃO HÁ TRAVA DE DUPLICIDADE, ENTÃO A MESMA NOTA PODE SER LANÇADA DUAS VEZES ---
    @Test
    void mesmaNotaPodeSerLancadaDuasVezes() {
        Assertions.assertEquals(HttpStatus.OK, api.post("lancarNota",
                pedidoDeNota(aluno, "6.00", null), tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, api.post("lancarNota",
                pedidoDeNota(aluno, "6.00", null), tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(2L, notasDoAluno(aluno));
    }
}
