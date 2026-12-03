package erp.uniaura.services.web.tcc;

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

import java.util.List;
import java.util.Map;

@TesteDeIntegracao
class TccAcessoPorVinculoIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoCoordenador;
    private AlunoCriado aluno;
    private ProfessorCriado orientador;
    private Long tccUid;

    // --- MONTA O CENÁRIO COM COORDENADOR, ALUNO, ORIENTADOR E UM TCC ABERTO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        orientador = cenario.criarProfessor();

        ResponseEntity<Map<String, Object>> resposta = api.post("abrirTcc", Map.of(
                "alunoUid", aluno.alunoUid(),
                "titulo", "Acesso por vínculo",
                "professorOrientadorUid", orientador.professorUid(),
                "periodoLetivo", "2026/1"), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        tccUid = ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- AUTENTICA E DEVOLVE O TOKEN DO E-MAIL INFORMADO ---
    private String token(String email) {
        return api.entrar(email, CriadorDeCenario.SENHA);
    }

    // --- CONSULTA O STATUS DO DETALHAMENTO DO TCC ---
    private HttpStatusCode detalhar(String token) {
        return api.get("detalharTcc", Map.of("uid", tccUid), token).getStatusCode();
    }

    // --- CONSULTA O STATUS DA LISTAGEM DE MEMBROS DA BANCA ---
    private HttpStatusCode membrosDaBanca(String token) {
        return api.get("pesquisarMembrosDaBanca", Map.of("tccUid", tccUid), token).getStatusCode();
    }

    // --- CONSULTA O STATUS DA LISTAGEM DE ENTREGAS DO TCC ---
    private HttpStatusCode entregas(String token) {
        return api.get("pesquisarEntregasDoTcc", Map.of("tccUid", tccUid), token).getStatusCode();
    }

    // --- ORIENTADOR ACESSA O TCC ---
    @Test
    void orientadorAcessaOTcc() {
        String t = token(orientador.email());

        Assertions.assertEquals(HttpStatus.OK, detalhar(t));
        Assertions.assertEquals(HttpStatus.OK, membrosDaBanca(t));
        Assertions.assertEquals(HttpStatus.OK, entregas(t));
    }

    // --- PROFESSOR SEM VÍNCULO NÃO ACESSA O TCC ---
    @Test
    void professorSemVinculoNaoAcessaOTcc() {
        String t = token(cenario.criarProfessor().email());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, detalhar(t));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, membrosDaBanca(t));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, entregas(t));
    }

    // --- QUEM NÃO TEM ACESSO RECEBE A MESMA RESPOSTA DE QUANDO O TCC NÃO EXISTE: NÃO DESCOBRE QUE ELE EXISTE ---
    @Test
    void semAcessoEhIndistinguivelDeInexistente() {
        String t = token(cenario.criarProfessor().email());

        ResponseEntity<Map<String, Object>> semAcesso = api.get("detalharTcc", Map.of("uid", tccUid), t);
        ResponseEntity<Map<String, Object>> inexistente = api.get("detalharTcc", Map.of("uid", 1L), t);

        Assertions.assertEquals(inexistente.getStatusCode(), semAcesso.getStatusCode());
        Assertions.assertEquals(inexistente.getBody().get("message"), semAcesso.getBody().get("message"));
    }

    // --- MEMBRO DA BANCA ACESSA O TCC DEPOIS DE CONVOCADO ---
    @Test
    void membroDaBancaAcessaOTccDepoisDeConvocado() {
        ProfessorCriado membro = cenario.criarProfessor();
        String t = token(membro.email());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, detalhar(t));

        Assertions.assertEquals(HttpStatus.OK, api.post("convocarMembroDaBanca",
                Map.of("tccUid", tccUid, "professorUid", membro.professorUid()), tokenDoCoordenador).getStatusCode());

        Assertions.assertEquals(HttpStatus.OK, detalhar(t));
    }

    // --- ALUNO DONO ACESSA O PRÓPRIO TCC E OUTRO ALUNO NÃO ---
    @Test
    void alunoDonoAcessaOProprioTccEOutroAlunoNao() {
        AlunoCriado outro = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, entregas(token(outro.email())));
        Assertions.assertEquals(HttpStatus.OK, entregas(token(aluno.email())));
    }

    // --- COORDENAÇÃO E ADMIN CONTINUAM ACESSANDO ---
    @Test
    void coordenacaoEAdminContinuamAcessando() {
        Assertions.assertEquals(HttpStatus.OK, detalhar(tokenDoCoordenador));
        Assertions.assertEquals(HttpStatus.OK, entregas(tokenDoCoordenador));
    }

    // --- SECRETARIA VÊ O CADASTRO, MAS NÃO AS ENTREGAS ---
    @Test
    void secretariaVeOCadastroMasNaoAsEntregas() {
        String t = token(cenario.criarUsuario(TipoUsuario.SECRETARIA).email());

        Assertions.assertEquals(HttpStatus.OK, detalhar(t));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, entregas(t));
    }

    // --- A LISTA DO PROFESSOR TRAZ SÓ OS TCCs DELE ---
    @Test
    void listaDoProfessorTrazSoOsTccsComVinculo() {
        ProfessorCriado outroProfessor = cenario.criarProfessor();
        AlunoCriado outroAluno = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, api.post("abrirTcc", Map.of(
                "alunoUid", outroAluno.alunoUid(),
                "titulo", "TCC de outro orientador",
                "professorOrientadorUid", outroProfessor.professorUid(),
                "periodoLetivo", "2026/1"), tokenDoCoordenador).getStatusCode());

        ResponseEntity<Map<String, Object>> minhaLista = api.get("pesquisarTccs", Map.of(
                "qtd", 100), token(orientador.email()));

        Assertions.assertEquals(HttpStatus.OK, minhaLista.getStatusCode());
        Assertions.assertEquals(1, ((Number) minhaLista.getBody().get("total")).intValue());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itens = (List<Map<String, Object>>) minhaLista.getBody().get("lista");

        Assertions.assertEquals(tccUid, ((Number) itens.get(0).get("uid")).longValue());

        ResponseEntity<Map<String, Object>> doCoordenador = api.get("pesquisarTccs", Map.of(
                "qtd", 100), tokenDoCoordenador);

        Assertions.assertTrue(((Number) doCoordenador.getBody().get("total")).intValue() >= 2,
                "a coordenação continua vendo todos");
    }

    // --- LISTA DO PROFESSOR SEM VÍNCULO VEM VAZIA ---
    @Test
    void listaDoProfessorSemVinculoVemVazia() {
        ResponseEntity<Map<String, Object>> lista = api.get("pesquisarTccs", Map.of(
                "qtd", 100), token(cenario.criarProfessor().email()));

        Assertions.assertEquals(HttpStatus.OK, lista.getStatusCode());
        Assertions.assertEquals(0, ((Number) lista.getBody().get("total")).intValue());
        Assertions.assertFalse(lista.getBody().toString().contains("Acesso por vínculo"));
    }

    // --- MEMBRO DA BANCA VÊ O TCC NA LISTA ---
    @Test
    void membroDaBancaVeOTccNaLista() {
        ProfessorCriado membro = cenario.criarProfessor();

        api.post("convocarMembroDaBanca", Map.of(
                "tccUid", tccUid, "professorUid", membro.professorUid()), tokenDoCoordenador);

        ResponseEntity<Map<String, Object>> lista = api.get("pesquisarTccs", Map.of(
                "qtd", 100), token(membro.email()));

        Assertions.assertEquals(1, ((Number) lista.getBody().get("total")).intValue());
    }
}
