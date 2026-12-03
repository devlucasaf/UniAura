package erp.uniaura.services.web.preMatricula;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.services.common.autenticacao.GerarTokenDeConfirmacaoComponent;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@TesteDeIntegracao
class PreMatriculaIntegracaoTest {

    private static final String SENHA = "Senha1234";

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    @Autowired
    private GerarTokenDeConfirmacaoComponent gerarTokenDeConfirmacaoComponent;

    private ApiDeTeste api;
    private String email;
    private String cpf;

    // --- CRIA A API, UM E-MAIL ÚNICO E UM CPF VÁLIDO ANTES DE CADA TESTE ---
    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);
        email = "novo-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        cpf = cpfValidoAleatorio();
    }

    // --- GERA UM CPF COM DÍGITOS VERIFICADORES CORRETOS, PARA CADA TESTE TER O SEU ---
    private String cpfValidoAleatorio() {
        Random random = new Random();
        int[] d = new int[11];

        for (int i = 0; i < 9; i++) {
            d[i] = random.nextInt(10);
        }

        for (int j = 9; j < 11; j++) {
            int soma = 0;

            for (int i = 0; i < j; i++) {
                soma += d[i] * (j + 1 - i);
            }

            int resto = (soma * 10) % 11;

            d[j] = resto == 10 ? 0 : resto;
        }

        StringBuilder cpf = new StringBuilder();

        for (int digito : d) {
            cpf.append(digito);
        }

        return cpf.toString();
    }

    // --- MONTA O CORPO DE UM PEDIDO DE PRÉ-MATRÍCULA ---
    private Map<String, Object> pedido(String comEmail, String comCpf) {
        Map<String, Object> pedido = new HashMap<>();

        pedido.put("nome", "Aluno Novo de Teste");
        pedido.put("email", comEmail);
        pedido.put("emailPessoal", "pessoal-" + UUID.randomUUID() + "@exemplo.com");
        pedido.put("senha", SENHA);
        pedido.put("turno", "NOITE");
        pedido.put("dataNascimento", "2000-04-10");
        pedido.put("cpf", comCpf);
        pedido.put("telefone", "74999998888");
        pedido.put("curso", "Ciência da Computação");
        pedido.put("termoConsentimento", true);

        return pedido;
    }

    // --- ENVIA O PEDIDO DE PRÉ-MATRÍCULA ---
    private ResponseEntity<Map<String, Object>> cadastrar(String comEmail, String comCpf) {
        return api.post("realizarPreMatricula", pedido(comEmail, comCpf), null);
    }

    // --- CONSULTA SE O USUÁRIO JÁ ESTÁ ATIVO ---
    private boolean estaAtivo(String doEmail) {
        return cenario.consultar("select u.ativo from Usuario u where u.email = ?1", Boolean.class, doEmail);
    }

    // --- TENTA AUTENTICAR COM O E-MAIL INFORMADO E A SENHA PADRÃO ---
    private ResponseEntity<Map<String, Object>> entrar(String comEmail) {
        return api.post("autenticarUsuario", Map.of("email", comEmail, "senha", SENHA), null);
    }

    // --- O E-MAIL REAL SÓ EXISTE NA CAIXA POSTAL ---
    private String plantarTokenDeConfirmacao(String doEmail) {
        GerarTokenDeConfirmacaoComponent.TokenGerado gerado = gerarTokenDeConfirmacaoComponent.gerarTokenConfirmacao();

        cenario.substituirConfirmacaoDeCadastro(doEmail, gerado.hash(), OffsetDateTime.now().plusHours(48));

        return gerado.token();
    }

    // --- CADASTRO NOVO CRIA USUÁRIO INATIVO QUE NÃO CONSEGUE ENTRAR ---
    @Test
    void cadastroNovoCriaUsuarioInativoQueNaoConsegueEntrar() {
        ResponseEntity<Map<String, Object>> resposta = cadastrar(email, cpf);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertFalse(estaAtivo(email), "o usuário só ativa depois de confirmar o link");
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, entrar(email).getStatusCode());
    }

    // --- A RESPOSTA NÃO TRAZ MATRÍCULA NEM DADOS DO CADASTRO ---
    @Test
    void respostaNaoTrazMatriculaNemDadosDoCadastro() {
        Map<String, Object> corpo = cadastrar(email, cpf).getBody();

        Assertions.assertNotNull(corpo.get("mensagem"));
        Assertions.assertEquals(2, corpo.size(), "só a mensagem neutra e a validade do link");
        Assertions.assertFalse(corpo.toString().contains(email));
    }

    // --- O LINK VAI PARA O E-MAIL PESSOAL ---
    @Test
    void cadastroGravaUmaConfirmacaoPendente() {
        cadastrar(email, cpf);

        Long pendentes = cenario.consultar(
                "select count(c) from ConfirmacaoDeCadastro c where c.usuario.email = ?1 and c.consumidoEm is null",
                Long.class, email);

        Assertions.assertEquals(1L, pendentes);
    }

    // --- LINK CONFIRMADO ATIVA O ACESSO E MOSTRA O RA ---
    @Test
    void linkConfirmadoAtivaOAcessoEMostraORa() {
        cadastrar(email, cpf);

        String token = plantarTokenDeConfirmacao(email);
        ResponseEntity<Map<String, Object>> confirmacao = api.post(
                "confirmarPreMatricula", Map.of("token", token), null);

        Assertions.assertEquals(HttpStatus.OK, confirmacao.getStatusCode());
        Assertions.assertEquals(email, confirmacao.getBody().get("email"));
        Assertions.assertNotNull(confirmacao.getBody().get("matriculaRA"));
        Assertions.assertTrue(estaAtivo(email));
        Assertions.assertEquals(HttpStatus.OK, entrar(email).getStatusCode());
    }

    // --- O LINK SÓ SERVE UMA VEZ ---
    @Test
    void linkSoServeUmaVez() {
        cadastrar(email, cpf);

        String token = plantarTokenDeConfirmacao(email);

        Assertions.assertEquals(HttpStatus.OK, api.post("confirmarPreMatricula", Map.of(
                "token", token), null).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("confirmarPreMatricula", Map.of(
                "token", token), null).getStatusCode());
    }

    // --- LINK EXPIRADO NÃO ATIVA ---
    @Test
    void linkExpiradoNaoAtiva() {
        cadastrar(email, cpf);

        GerarTokenDeConfirmacaoComponent.TokenGerado gerado = gerarTokenDeConfirmacaoComponent.gerarTokenConfirmacao();

        cenario.substituirConfirmacaoDeCadastro(email, gerado.hash(), OffsetDateTime.now().minusMinutes(1));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("confirmarPreMatricula", Map.of(
                "token", gerado.token()), null).getStatusCode());
        Assertions.assertFalse(estaAtivo(email));
    }

    // --- TOKEN INVENTADO NÃO ATIVA ---
    @Test
    void tokenInventadoNaoAtiva() {
        cadastrar(email, cpf);

        String inventado = "A".repeat(43);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("confirmarPreMatricula", Map.of(
                "token", inventado), null).getStatusCode());
        Assertions.assertFalse(estaAtivo(email));
    }

    // --- TOKEN FORA DO FORMATO É RECUSADO NA VALIDAÇÃO ---
    @Test
    void tokenForaDoFormatoEhRecusadoNaValidacao() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("confirmarPreMatricula", Map.of(
                "token", "curto"), null).getStatusCode());
    }

    // --- NINGUÉM DESCOBRE SE UM E-MAIL OU CPF JÁ TEM CADASTRO ---
    @Test
    void emailJaCadastradoTemARespostaIdenticaENaoCriaOutroUsuario() {
        ResponseEntity<Map<String, Object>> primeira = cadastrar(email, cpf);
        ResponseEntity<Map<String, Object>> repetida = cadastrar(email, cpfValidoAleatorio());

        Assertions.assertEquals(HttpStatus.OK, primeira.getStatusCode());
        Assertions.assertEquals(primeira.getStatusCode(), repetida.getStatusCode());
        Assertions.assertEquals(primeira.getBody(), repetida.getBody());

        Long usuarios = cenario.consultar("select count(u) from Usuario u where u.email = ?1", Long.class, email);

        Assertions.assertEquals(1L, usuarios);
    }

    // --- CPF JÁ CADASTRADO TEM A RESPOSTA IDÊNTICA E NÃO CRIA OUTRO USUÁRIO ---
    @Test
    void cpfJaCadastradoTemARespostaIdenticaENaoCriaOutroUsuario() {
        ResponseEntity<Map<String, Object>> primeira = cadastrar(email, cpf);

        String outroEmail = "outro-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        ResponseEntity<Map<String, Object>> repetida = cadastrar(outroEmail, cpf);

        Assertions.assertEquals(primeira.getBody(), repetida.getBody());

        Long usuarios = cenario.consultar("select count(u) from Usuario u where u.email = ?1", Long.class, outroEmail);

        Assertions.assertEquals(0L, usuarios);
    }

    // --- QUEM NÃO RECEBEU O E-MAIL PODE PEDIR DE NOVO ---
    @Test
    void cadastroPendenteRepetidoSubstituiOLinkAnterior() {
        cadastrar(email, cpf);

        Long pendentesAntes = cenario.consultar(
                "select count(c) from ConfirmacaoDeCadastro c where c.usuario.email = ?1 and c.consumidoEm is null",
                Long.class, email);

        cadastrar(email, cpf);

        Long pendentesDepois = cenario.consultar(
                "select count(c) from ConfirmacaoDeCadastro c where c.usuario.email = ?1 and c.consumidoEm is null",
                Long.class, email);
        Long total = cenario.consultar(
                "select count(c) from ConfirmacaoDeCadastro c where c.usuario.email = ?1", Long.class, email);

        Assertions.assertEquals(1L, pendentesAntes);
        Assertions.assertEquals(1L, pendentesDepois, "só o link mais recente fica válido");
        Assertions.assertEquals(2L, total);
    }

    // --- CADASTRO JÁ CONFIRMADO NÃO GERA NOVO LINK ---
    @Test
    void cadastroJaConfirmadoNaoGeraNovoLink() {
        cadastrar(email, cpf);
        api.post("confirmarPreMatricula", Map.of(
                "token", plantarTokenDeConfirmacao(email)), null);

        cadastrar(email, cpf);

        Long pendentes = cenario.consultar(
                "select count(c) from ConfirmacaoDeCadastro c where c.usuario.email = ?1 and c.consumidoEm is null",
                Long.class, email);

        Assertions.assertEquals(0L, pendentes);
    }

    // --- SENHA SEM NÚMERO É RECUSADA ---
    @Test
    void senhaSemNumeroEhRecusada() {
        Map<String, Object> pedido = pedido(email, cpf);

        pedido.put("senha", "SomenteLetras");

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post(
                "realizarPreMatricula", pedido, null).getStatusCode());
    }

    // --- SENHA CURTA É RECUSADA ---
    @Test
    void senhaCurtaEhRecusada() {
        Map<String, Object> pedido = pedido(email, cpf);

        pedido.put("senha", "Ab1");

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post(
                "realizarPreMatricula", pedido, null).getStatusCode());
    }

    // --- CPF COM DÍGITO VERIFICADOR ERRADO É RECUSADO ---
    @Test
    void cpfComDigitoVerificadorErradoEhRecusado() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrar(email, "11111111111").getStatusCode());
        Assertions.assertEquals(0L, (long) cenario.consultar(
                "select count(u) from Usuario u where u.email = ?1", Long.class, email));
    }
}
