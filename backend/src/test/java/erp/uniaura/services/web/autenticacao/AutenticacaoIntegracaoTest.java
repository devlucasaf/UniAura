package erp.uniaura.services.web.autenticacao;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.services.common.usuario.CriarUsuarioComponent;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.UUID;

@TesteDeIntegracao
class AutenticacaoIntegracaoTest {

    private static final String SENHA = "Senha@12345";
    private static final String PREFIXO = "/uniaura/";

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriarUsuarioComponent criarUsuarioComponent;

    private String email;

    // --- CRIA UM USUÁRIO ALUNO NOVO ANTES DE CADA TESTE ---
    @BeforeEach
    void criarUsuarioDeTeste() {
        email = "aluno-" + UUID.randomUUID() + "@teste.uniaura.edu.br";

        criarUsuarioComponent.criar("Aluno de Teste", email, SENHA,
                null, null, null, true, TipoUsuario.ALUNO);
    }

    // --- ENVIA POST JSON COM TOKEN OPCIONAL ---
    private ResponseEntity<Map<String, Object>> post(String funcionalidade, Object corpo, String token) {
        HttpHeaders cabecalhos = new HttpHeaders();

        cabecalhos.setContentType(MediaType.APPLICATION_JSON);

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(PREFIXO + funcionalidade + ".v1", HttpMethod.POST, new HttpEntity<>(corpo, cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- ENVIA GET COM TOKEN OPCIONAL ---
    private ResponseEntity<Map<String, Object>> get(String funcionalidade, String token) {
        HttpHeaders cabecalhos = new HttpHeaders();

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(PREFIXO + funcionalidade + ".v1", HttpMethod.GET, new HttpEntity<>(cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- AUTENTICA O USUÁRIO DE TESTE E DEVOLVE O CORPO DA RESPOSTA ---
    private Map<String, Object> entrar() {
        ResponseEntity<Map<String, Object>> resposta = post("autenticarUsuario",
                Map.of("email", email, "senha", SENHA), null);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return resposta.getBody();
    }

    // --- LOGIN VÁLIDO DEVOLVE TOKENS E DADOS DO USUÁRIO ---
    @Test
    void loginComCredenciaisValidasDevolveTokensEDadosDoUsuario() {
        Map<String, Object> corpo = entrar();

        Assertions.assertNotNull(corpo.get("token"));
        Assertions.assertNotNull(corpo.get("refreshToken"));

        @SuppressWarnings("unchecked")
        Map<String, Object> usuario = (Map<String, Object>) corpo.get("usuario");

        Assertions.assertEquals(email, usuario.get("email"));
        Assertions.assertEquals("ALUNO", usuario.get("role"));
    }

    // --- LOGIN COM SENHA ERRADA RETORNA 422 ---
    @Test
    void loginComSenhaErradaDa422() {
        ResponseEntity<Map<String, Object>> resposta = post("autenticarUsuario",
                Map.of("email", email, "senha", "errada"), null);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }

    // --- O E-MAIL INEXISTENTE E A SENHA ERRADA DÃO A MESMA RESPOSTA, PARA NÃO REVELAR QUEM TEM CADASTRO ---
    @Test
    void emailInexistenteEhIndistinguivelDeSenhaErrada() {
        ResponseEntity<Map<String, Object>> senhaErrada = post("autenticarUsuario",
                Map.of("email", email, "senha", "errada"), null);
        ResponseEntity<Map<String, Object>> inexistente = post("autenticarUsuario",
                Map.of(
                        "email", "ninguem-" + UUID.randomUUID() + "@teste.uniaura.edu.br",
                        "senha", "qualquer"), null);

        Assertions.assertEquals(senhaErrada.getStatusCode(), inexistente.getStatusCode());
        Assertions.assertEquals(senhaErrada.getBody().get("message"), inexistente.getBody().get("message"));
    }

    // --- LOGIN SEM E-MAIL É RECUSADO PELA VALIDAÇÃO ---
    @Test
    void loginSemEmailEhRecusadoPelaValidacao() {
        ResponseEntity<Map<String, Object>> resposta = post("autenticarUsuario", Map.of("senha", SENHA), null);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }

    // --- RENOVAR TOKEN COM REFRESH VÁLIDO DEVOLVE NOVOS TOKENS ---
    @Test
    void renovarTokenComRefreshValidoDevolveNovosTokens() {
        String refresh = (String) entrar().get("refreshToken");

        ResponseEntity<Map<String, Object>> resposta = post("renovarToken",
                Map.of("refreshToken", refresh), null);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertNotNull(resposta.getBody().get("token"));
    }

    // --- ACCESS TOKEN NÃO SERVE PARA RENOVAR ---
    @Test
    void accessTokenNaoServeParaRenovar() {
        String acesso = (String) entrar().get("token");

        ResponseEntity<Map<String, Object>> resposta = post("renovarToken",
                Map.of("refreshToken", acesso), null);

        Assertions.assertTrue(resposta.getStatusCode().is4xxClientError());
    }

    // --- FASE 1.2: O REFRESH TOKEN É ROTACIONADO; DEPOIS DE USADO, NÃO SERVE MAIS ---
    @Test
    void refreshTokenSoServeUmaVez() {
        String refresh = (String) entrar().get("refreshToken");

        Assertions.assertEquals(HttpStatus.OK, post("renovarToken",
                Map.of("refreshToken", refresh), null).getStatusCode());

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, post("renovarToken",
                Map.of("refreshToken", refresh), null).getStatusCode());
    }

    // --- ENDPOINT PROTEGIDO SEM TOKEN RETORNA 401 ---
    @Test
    void endpointProtegidoSemTokenDa401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED,
                get("consultarMeuProgressoDeAtividadesComplementares", null).getStatusCode());
    }

    // --- ENDPOINT PROTEGIDO COM TOKEN INVÁLIDO RETORNA 401 ---
    @Test
    void endpointProtegidoComTokenInvalidoDa401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED,
                get("consultarMeuProgressoDeAtividadesComplementares", "isso-nao-e-um-jwt").getStatusCode());
    }

    // --- UM REFRESH TOKEN NÃO PODE SER USADO COMO ACCESS TOKEN NUM ENDPOINT PROTEGIDO ---
    @Test
    void refreshTokenNaoAcessaEndpointProtegido() {
        String refresh = (String) entrar().get("refreshToken");

        Assertions.assertFalse(get("consultarMeuProgressoDeAtividadesComplementares", refresh)
                .getStatusCode()
                .is2xxSuccessful());
    }

    // --- ALUNO NÃO ACESSA ENDPOINT DA COORDENAÇÃO ---
    @Test
    void alunoNaoAcessaEndpointDaCoordenacao() {
        String acesso = (String) entrar().get("token");

        Assertions.assertEquals(HttpStatus.FORBIDDEN, get("pesquisarAtividadesComplementares", acesso).getStatusCode());
    }

    // --- ALUNO ACESSA ENDPOINT DO PRÓPRIO PERFIL ---
    @Test
    void alunoAcessaEndpointDoProprioPerfil() {
        String acesso = (String) entrar().get("token");

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, get("consultarMeuProgressoDeAtividadesComplementares",
                acesso).getStatusCode());
    }

    // --- ENDPOINT PÚBLICO NÃO PEDE TOKEN ---
    @Test
    void endpointPublicoNaoPedeToken() {
        Assertions.assertEquals(HttpStatus.OK, get("pesquisarEventosPublicos", null).getStatusCode());
    }
}
