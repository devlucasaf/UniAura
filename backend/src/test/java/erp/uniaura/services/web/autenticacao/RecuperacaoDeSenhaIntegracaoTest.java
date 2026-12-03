package erp.uniaura.services.web.autenticacao;

import erp.uniaura.TesteDeIntegracao;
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

@TesteDeIntegracao
class RecuperacaoDeSenhaIntegracaoTest {

    private static final String CPF = "529.982.247-25";
    private static final LocalDate NASCIMENTO = LocalDate.of(1998, 5, 20);
    private static final String CODIGO = "ABCD2345";
    private static final String NOVA_SENHA = "NovaSenha@789";

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private UsuarioCriado usuario;

    // --- MONTA O CLIENTE DE API E UM USUÁRIO COM IDENTIDADE ANTES DE CADA TESTE ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        usuario = cenario.criarUsuarioComIdentidade(TipoUsuario.ALUNO, CPF, NASCIMENTO, true);
    }

    // --- ENVIA A SOLICITAÇÃO DE RECUPERAÇÃO DE SENHA ---
    private ResponseEntity<Map<String, Object>> solicitar(String email, String cpf, LocalDate nascimento) {
        return api.post("solicitarRecuperacaoDeSenha",
                Map.of("email", email, "cpf", cpf, "dataNascimento", nascimento.toString()), null);
    }

    // --- ENVIA A REDEFINIÇÃO DE SENHA COM O CÓDIGO INFORMADO ---
    private ResponseEntity<Map<String, Object>> redefinir(String codigo) {
        return api.post("redefinirSenha", Map.of("email",
                usuario.email(), "codigo", codigo, "novaSenha", NOVA_SENHA), null);
    }

    // --- CONTA OS PEDIDOS DE RECUPERAÇÃO PENDENTES DO USUÁRIO ---
    private Long pedidosPendentes() {
        return cenario.consultar("select count(p) from PedidoRecuperacaoSenha p where p.usuario.uid = ?1 and p.consumidoEm is null",
                Long.class, usuario.uid());
    }

    // --- VERIFICA SE O LOGIN FUNCIONA COM A SENHA INFORMADA ---
    private boolean consegueEntrarCom(String senha) {
        return api.post("autenticarUsuario", Map.of("email",
                usuario.email(), "senha", senha), null).getStatusCode() == HttpStatus.OK;
    }

    // --- SOLICITAÇÃO VÁLIDA CRIA PEDIDO E NÃO DEVOLVE O CÓDIGO ---
    @Test
    void solicitacaoValidaCriaPedidoENaoDevolveOCodigo() {
        ResponseEntity<Map<String, Object>> resposta = solicitar(usuario.email(), CPF, NASCIMENTO);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertNull(resposta.getBody().get("codigoSimulado"));
        Assertions.assertFalse(resposta.getBody().toString().toLowerCase().contains("codigo="), "a resposta não pode trazer código algum");
        Assertions.assertEquals(1L, pedidosPendentes());
    }

    // --- NINGUÉM DESCOBRE SE UM E-MAIL TEM CADASTRO NEM SE CPF E NASCIMENTO ESTÃO CERTOS: A RESPOSTA É IDÊNTICA ---
    @Test
    void respostaEhIdenticaParaDadosCertosDadosErradosEEmailInexistente() {
        ResponseEntity<Map<String, Object>> certos = solicitar(usuario.email(), CPF, NASCIMENTO);
        ResponseEntity<Map<String, Object>> cpfErrado = solicitar(usuario.email(), "111.444.777-35", NASCIMENTO);
        ResponseEntity<Map<String, Object>> inexistente = solicitar("ninguem-" +
                java.util.UUID.randomUUID() + "@teste.uniaura.edu.br", CPF, NASCIMENTO);

        Assertions.assertEquals(HttpStatus.OK, certos.getStatusCode());
        Assertions.assertEquals(certos.getStatusCode(), cpfErrado.getStatusCode());
        Assertions.assertEquals(certos.getStatusCode(), inexistente.getStatusCode());
        Assertions.assertEquals(certos.getBody(), cpfErrado.getBody());
        Assertions.assertEquals(certos.getBody(), inexistente.getBody());
    }

    // --- DADOS ERRADOS NÃO CRIAM PEDIDO ---
    @Test
    void dadosErradosNaoCriamPedido() {
        solicitar(usuario.email(), "111.444.777-35", NASCIMENTO);
        solicitar(usuario.email(), CPF, NASCIMENTO.plusDays(1));

        Assertions.assertEquals(0L, pedidosPendentes());
    }

    // --- USUÁRIO INATIVO NÃO CRIA PEDIDO ---
    @Test
    void usuarioInativoNaoCriaPedido() {
        UsuarioCriado inativo = cenario.criarUsuarioComIdentidade(TipoUsuario.ALUNO, "111.444.777-35", NASCIMENTO, false);

        solicitar(inativo.email(), "111.444.777-35", NASCIMENTO);

        Long pedidos = cenario.consultar("select count(p) from PedidoRecuperacaoSenha p where p.usuario.uid = ?1",
                Long.class, inativo.uid());

        Assertions.assertEquals(0L, pedidos);
    }

    // --- NOVA SOLICITAÇÃO SUBSTITUI O PEDIDO ANTERIOR ---
    @Test
    void novaSolicitacaoSubstituiOPedidoAnterior() {
        solicitar(usuario.email(), CPF, NASCIMENTO);
        solicitar(usuario.email(), CPF, NASCIMENTO);

        Assertions.assertEquals(1L, pedidosPendentes());
    }

    // --- CÓDIGO CERTO REDEFINE A SENHA E INVALIDA O PEDIDO ---
    @Test
    void codigoCertoRedefineASenhaEInvalidaOPedido() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        Assertions.assertEquals(HttpStatus.OK, redefinir(CODIGO).getStatusCode());
        Assertions.assertTrue(consegueEntrarCom(NOVA_SENHA));
        Assertions.assertFalse(consegueEntrarCom(CriadorDeCenario.SENHA));
        Assertions.assertEquals(0L, pedidosPendentes());
    }

    // --- O CÓDIGO É ACEITO EM MINÚSCULAS ---
    @Test
    void codigoEhAceitoEmMinusculas() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        Assertions.assertEquals(HttpStatus.OK, redefinir(CODIGO.toLowerCase()).getStatusCode());
    }

    // --- O CÓDIGO SÓ SERVE UMA VEZ ---
    @Test
    void codigoSoServeUmaVez() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        Assertions.assertEquals(HttpStatus.OK, redefinir(CODIGO).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir(CODIGO).getStatusCode());
    }

    // --- CÓDIGO EXPIRADO É RECUSADO ---
    @Test
    void codigoExpiradoEhRecusado() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().minusMinutes(1));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir(CODIGO).getStatusCode());
        Assertions.assertTrue(consegueEntrarCom(CriadorDeCenario.SENHA));
    }

    // --- CÓDIGO ERRADO É RECUSADO E A SENHA NÃO MUDA ---
    @Test
    void codigoErradoEhRecusadoEASenhaNaoMuda() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir("ZZZZ9999").getStatusCode());
        Assertions.assertTrue(consegueEntrarCom(CriadorDeCenario.SENHA));
    }

    // --- DEPOIS DE 5 ERROS O PEDIDO MORRE: NEM O CÓDIGO CERTO SERVE MAIS, É PRECISO SOLICITAR OUTRO ---
    @Test
    void cincoErrosInvalidamOPedidoMesmoParaOCodigoCerto() {
        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        for (int i = 0; i < 5; i++) {
            Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir("ZZZZ999" + i).getStatusCode());
        }

        Assertions.assertEquals(0L, pedidosPendentes());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir(CODIGO).getStatusCode());
        Assertions.assertTrue(consegueEntrarCom(CriadorDeCenario.SENHA));
    }

    // --- PEDIDO INEXISTENTE, EXPIRADO, CÓDIGO ERRADO E E-MAIL INEXISTENTE DÃO A MESMA MENSAGEM ---
    @Test
    void todasAsFalhasDaRedefinicaoTemAMesmaMensagem() {
        ResponseEntity<Map<String, Object>> semPedido = redefinir(CODIGO);

        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        ResponseEntity<Map<String, Object>> codigoErrado = redefinir("ZZZZ9999");
        ResponseEntity<Map<String, Object>> emailInexistente = api.post("redefinirSenha",
                Map.of("email", "ninguem@teste.uniaura.edu.br", "codigo", CODIGO, "novaSenha", NOVA_SENHA), null);

        Assertions.assertEquals(semPedido.getBody().get("message"), codigoErrado.getBody().get("message"));
        Assertions.assertEquals(semPedido.getBody().get("message"), emailInexistente.getBody().get("message"));
    }

    // --- CÓDIGO DE SEIS NÚMEROS DO FORMATO ANTIGO É RECUSADO NA VALIDAÇÃO ---
    @Test
    void codigoDeSeisNumerosDoFormatoAntigoEhRecusadoNaValidacao() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, redefinir("123456").getStatusCode());
    }

    // --- PEDIDO NÃO SERVE PARA OUTRO USUÁRIO ---
    @Test
    void pedidoNaoServeParaOutroUsuario() {
        UsuarioCriado outro = cenario.criarUsuarioComIdentidade(TipoUsuario.ALUNO, "111.444.777-35", NASCIMENTO, true);

        cenario.criarPedidoDeRecuperacao(usuario.uid(), CODIGO, OffsetDateTime.now().plusMinutes(10));

        ResponseEntity<Map<String, Object>> resposta = api.post("redefinirSenha",
                Map.of("email", outro.email(), "codigo", CODIGO, "novaSenha", NOVA_SENHA), null);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }
}
