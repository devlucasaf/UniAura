package erp.uniaura.services.web.estagio;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.ProfessorCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Map;

@TesteDeIntegracao
class EstagioAcessoPorVinculoIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoCoordenador;
    private AlunoCriado aluno;
    private ProfessorCriado orientador;
    private Long estagioUid;

    // --- MONTA O CENÁRIO COM COORDENADOR, ALUNO, ORIENTADOR E UM ESTÁGIO ABERTO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        orientador = cenario.criarProfessor();

        ResponseEntity<Map<String, Object>> resposta = api.post("abrirEstagio", Map.of(
                "alunoUid", aluno.alunoUid(),
                "empresaConcedente", "Empresa de Teste Ltda",
                "supervisorEmpresa", "Supervisor",
                "professorOrientadorUid", orientador.professorUid(),
                "dataInicio", LocalDate.now().minusDays(10).toString(),
                "dataFimPrevista", LocalDate.now().plusMonths(6).toString(),
                "cargaHorariaTotal", 300), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        estagioUid = ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- AUTENTICA E DEVOLVE O TOKEN DO E-MAIL INFORMADO ---
    private String token(String email) {
        return api.entrar(email, CriadorDeCenario.SENHA);
    }

    // --- CONSULTA O STATUS DO DETALHAMENTO DO ESTÁGIO ---
    private HttpStatusCode detalhar(String token) {
        return api.get("detalharEstagio", Map.of("uid", estagioUid), token).getStatusCode();
    }

    // --- CONSULTA O STATUS DA LISTAGEM DE RELATÓRIOS DO ESTÁGIO ---
    private HttpStatusCode relatorios(String token) {
        return api.get("pesquisarRelatoriosDoEstagio", Map.of("estagioUid", estagioUid), token).getStatusCode();
    }

    // --- ENVIA UM RELATÓRIO DE ESTÁGIO COM O TOKEN INFORMADO ---
    private ResponseEntity<Map<String, Object>> enviarRelatorio(String token) {
        return api.postMultipart("enviarRelatorioDeEstagio", Map.of(
                "estagioUid", estagioUid,
                "periodoReferencia", "2026-03",
                "horasRegistradas", 40,
                "descricaoAtividades", "Atividades do período"), token);
    }

    // --- ORIENTADOR ACESSA O ESTÁGIO ---
    @Test
    void orientadorAcessaOEstagio() {
        String t = token(orientador.email());

        Assertions.assertEquals(HttpStatus.OK, detalhar(t));
        Assertions.assertEquals(HttpStatus.OK, relatorios(t));
    }

    // --- PROFESSOR QUE NÃO ORIENTA NÃO ACESSA O ESTÁGIO ---
    @Test
    void professorQueNaoOrientaNaoAcessaOEstagio() {
        String t = token(cenario.criarProfessor().email());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, detalhar(t));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, relatorios(t));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarRelatorio(t).getStatusCode());
    }

    // --- SEM ACESSO É INDISTINGUÍVEL DE INEXISTENTE ---
    @Test
    void semAcessoEhIndistinguivelDeInexistente() {
        String t = token(cenario.criarProfessor().email());

        ResponseEntity<Map<String, Object>> semAcesso = api.get("detalharEstagio", Map.of("uid", estagioUid), t);
        ResponseEntity<Map<String, Object>> inexistente = api.get("detalharEstagio", Map.of("uid", 1L), t);

        Assertions.assertEquals(inexistente.getBody().get("message"), semAcesso.getBody().get("message"));
    }

    // --- PROFESSOR QUE NÃO ORIENTA NÃO ANALISA RELATÓRIO ---
    @Test
    void professorQueNaoOrientaNaoAnalisaRelatorio() {
        Long relatorio = ((Number) enviarRelatorio(token(aluno.email())).getBody().get("uid")).longValue();
        String intruso = token(cenario.criarProfessor().email());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("analisarRelatorioDeEstagio",
                Map.of("relatorioUid", relatorio, "status", "APROVADO"), intruso).getStatusCode());

        Assertions.assertEquals(HttpStatus.OK, api.post("analisarRelatorioDeEstagio",
                Map.of("relatorioUid", relatorio, "status", "APROVADO"), token(orientador.email())).getStatusCode());
    }

    // --- ALUNO DONO ACESSA E OUTRO ALUNO NÃO ---
    @Test
    void alunoDonoAcessaEOutroAlunoNao() {
        AlunoCriado outro = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, relatorios(token(outro.email())));
        Assertions.assertEquals(HttpStatus.OK, relatorios(token(aluno.email())));
    }

    // --- COORDENAÇÃO E SECRETARIA CONTINUAM ACESSANDO ---
    @Test
    void coordenacaoESecretariaContinuamAcessando() {
        Assertions.assertEquals(HttpStatus.OK, detalhar(tokenDoCoordenador));
        Assertions.assertEquals(HttpStatus.OK, detalhar(token(cenario.criarUsuario(TipoUsuario.SECRETARIA).email())));
    }

    // --- LISTA DO PROFESSOR TRAZ SÓ OS ESTÁGIOS QUE ORIENTA ---
    @Test
    void listaDoProfessorTrazSoOsEstagiosQueOrienta() {
        ProfessorCriado outroProfessor = cenario.criarProfessor();
        AlunoCriado outroAluno = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, api.post("abrirEstagio", Map.of(
                "alunoUid", outroAluno.alunoUid(),
                "empresaConcedente", "Outra Empresa",
                "supervisorEmpresa", "Supervisor",
                "professorOrientadorUid", outroProfessor.professorUid(),
                "dataInicio", LocalDate.now().toString(),
                "dataFimPrevista", LocalDate.now().plusMonths(3).toString(),
                "cargaHorariaTotal", 100), tokenDoCoordenador).getStatusCode());

        ResponseEntity<Map<String, Object>> minhaLista = api.get(
                "pesquisarEstagios", Map.of("qtd", 100), token(orientador.email()));

        Assertions.assertEquals(1, ((Number) minhaLista.getBody().get("total")).intValue());
    }
}
