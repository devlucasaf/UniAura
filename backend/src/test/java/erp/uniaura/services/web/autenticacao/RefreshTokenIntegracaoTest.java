package erp.uniaura.services.web.autenticacao;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.infra.security.TokenService;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.UsuarioCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@TesteDeIntegracao
class RefreshTokenIntegracaoTest {

    private static final String CPF = "529.982.247-25";
    private static final LocalDate NASCIMENTO = LocalDate.of(1998, 5, 20);

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    @Autowired
    private TokenService tokenService;

    private ApiDeTeste api;
    private UsuarioCriado usuario;

    // --- MONTA O CLIENTE DE API E UM USUÁRIO COM IDENTIDADE ANTES DE CADA TESTE ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        usuario = cenario.criarUsuarioComIdentidade(TipoUsuario.ALUNO, CPF, NASCIMENTO, true);
    }

    // --- AUTENTICA O USUÁRIO E DEVOLVE O CORPO DA RESPOSTA ---
    private Map<String, Object> entrar(String email) {
        ResponseEntity<Map<String, Object>> resposta = api.post("autenticarUsuario",
                Map.of("email", email, "senha", CriadorDeCenario.SENHA), null);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return resposta.getBody();
    }

    // --- ENVIA O PEDIDO DE RENOVAÇÃO COM O REFRESH TOKEN ---
    private ResponseEntity<Map<String, Object>> renovar(String refresh) {
        return api.post("renovarToken", Map.of("refreshToken", refresh), null);
    }

    // --- CONTA AS SESSÕES ATIVAS DO USUÁRIO ---
    private Long sessoesAtivasDe(UsuarioCriado de) {
        return cenario.consultar("select count(r) from RefreshToken r where r.usuario.uid = ?1 and r.revogadoEm is null",
                Long.class, de.uid());
    }

    // --- LOGIN REGISTRA O REFRESH TOKEN NO BANCO ---
    @Test
    void loginRegistraORefreshTokenNoBanco() {
        entrar(usuario.email());

        Assertions.assertEquals(1L, sessoesAtivasDe(usuario));
    }

    // --- RENOVAR ENTREGA NOVOS TOKENS E REVOGA O ANTIGO ---
    @Test
    void renovarEntregaNovosTokensERevogaOAntigo() {
        String antigo = (String) entrar(usuario.email()).get("refreshToken");

        ResponseEntity<Map<String, Object>> resposta = renovar(antigo);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertNotEquals(antigo, resposta.getBody().get("refreshToken"));
        Assertions.assertEquals(1L, sessoesAtivasDe(usuario), "só o token novo fica ativo");
    }

    // --- O TOKEN NOVO DA ROTAÇÃO FUNCIONA EM SEGUIDA ---
    @Test
    void oTokenNovoDaRotacaoFuncionaEmSeguida() {
        String antigo = (String) entrar(usuario.email()).get("refreshToken");
        String novo = (String) renovar(antigo).getBody().get("refreshToken");

        Assertions.assertEquals(HttpStatus.OK, renovar(novo).getStatusCode());
    }

    // --- UM TOKEN JÁ USADO REAPARECE ---
    @Test
    void reusoDeTokenJaUsadoEncerraTodasAsSessoes() {
        String antigo = (String) entrar(usuario.email()).get("refreshToken");
        String novo = (String) renovar(antigo).getBody().get("refreshToken");

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(antigo).getStatusCode());
        Assertions.assertEquals(0L, sessoesAtivasDe(usuario));
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(novo).getStatusCode());
    }

    // --- REUSO DE UM USUÁRIO NÃO AFETA AS SESSÕES DE OUTRO ---
    @Test
    void reusoDeUmUsuarioNaoAfetaAsSessoesDeOutro() {
        UsuarioCriado outro = cenario.criarUsuarioComIdentidade(TipoUsuario.ALUNO, "111.444.777-35", NASCIMENTO, true);
        String doOutro = (String) entrar(outro.email()).get("refreshToken");
        String antigo = (String) entrar(usuario.email()).get("refreshToken");

        renovar(antigo);
        renovar(antigo);

        Assertions.assertEquals(1L, sessoesAtivasDe(outro));
        Assertions.assertEquals(HttpStatus.OK, renovar(doOutro).getStatusCode());
    }

    // --- TEXTO QUE NÃO É JWT RETORNA 401 ---
    @Test
    void textoQueNaoEhJwtDa401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar("isso-nao-e-um-jwt").getStatusCode());
    }

    // --- ACCESS TOKEN NÃO RENOVA E RETORNA 401 ---
    @Test
    void accessTokenNaoRenovaEDa401() {
        String acesso = (String) entrar(usuario.email()).get("token");

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(acesso).getStatusCode());
    }

    // --- UM TOKEN ASSINADO PELO SERVIDOR MAS NUNCA REGISTRADO NÃO RENOVA ---
    @Test
    void tokenAssinadoMasNaoRegistradoDa401() {
        // --- OBTÉM O USUÁRIO REAL SÓ PARA ASSINAR; NADA É REGISTRADO NO BANCO ---
        var emitido = tokenService.emitirRefreshToken(cenario.consultar("select u from Usuario u where u.uid = ?1",
                erp.uniaura.persistence.entities.Usuario.class, usuario.uid()));

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(emitido.token()).getStatusCode());
    }

    // --- USUÁRIO DESATIVADO NÃO RENOVA E PERDE TODAS AS SESSÕES ---
    @Test
    void usuarioDesativadoNaoRenovaEPerdeTodasAsSessoes() {
        String refresh = (String) entrar(usuario.email()).get("refreshToken");

        cenario.desativarUsuario(usuario.uid());

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(refresh).getStatusCode());
        Assertions.assertEquals(0L, sessoesAtivasDe(usuario));
    }

    // --- TROCAR A PRÓPRIA SENHA ENCERRA AS SESSÕES ---
    @Test
    void trocarAPropriaSenhaEncerraAsSessoes() {
        Map<String, Object> sessao = entrar(usuario.email());
        String refresh = (String) sessao.get("refreshToken");

        ResponseEntity<Map<String, Object>> troca = api.post("alterarMinhaSenha",
                Map.of("senhaAtual", CriadorDeCenario.SENHA, "novaSenha", "OutraSenha@456"), (String) sessao.get("token"));

        Assertions.assertEquals(HttpStatus.OK, troca.getStatusCode());
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(refresh).getStatusCode());
        Assertions.assertEquals(0L, sessoesAtivasDe(usuario));
    }

    // --- REDEFINIR SENHA PELA RECUPERAÇÃO ENCERRA AS SESSÕES ---
    @Test
    void redefinirSenhaPelaRecuperacaoEncerraAsSessoes() {
        String refresh = (String) entrar(usuario.email()).get("refreshToken");

        cenario.criarPedidoDeRecuperacao(usuario.uid(), "ABCD2345", OffsetDateTime.now().plusMinutes(10));

        ResponseEntity<Map<String, Object>> redefinicao = api.post("redefinirSenha",
                Map.of("email", usuario.email(), "codigo", "ABCD2345", "novaSenha", "NovaSenha@789"), null);

        Assertions.assertEquals(HttpStatus.OK, redefinicao.getStatusCode());
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, renovar(refresh).getStatusCode());
    }

    // --- APAGAR O USUÁRIO APAGA SUAS SESSÕES ---
    @Test
    void apagarOUsuarioApagaSuasSessoes() {
        entrar(usuario.email());

        cenario.apagarUsuario(usuario.uid());

        Long restantes = cenario.consultar("select count(r) from RefreshToken r where r.usuario.uid = ?1",
                Long.class, usuario.uid());

        Assertions.assertEquals(0L, restantes);
    }

    // --- USUÁRIO INATIVO, SENHA ERRADA E E-MAIL INEXISTENTE: A MESMA RESPOSTA NO LOGIN ---
    @Test
    void loginDeUsuarioInativoTemAMesmaRespostaDeSenhaErrada() {
        cenario.desativarUsuario(usuario.uid());

        ResponseEntity<Map<String, Object>> inativo = api.post("autenticarUsuario",
                Map.of("email", usuario.email(), "senha", CriadorDeCenario.SENHA), null);
        ResponseEntity<Map<String, Object>> inexistente = api.post("autenticarUsuario",
                Map.of("email", "ninguem-" + UUID.randomUUID() + "@teste.uniaura.edu.br", "senha", "qualquer"), null);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, inativo.getStatusCode());
        Assertions.assertEquals(inexistente.getStatusCode(), inativo.getStatusCode());
        Assertions.assertEquals(inexistente.getBody().get("message"), inativo.getBody().get("message"));
    }
}
