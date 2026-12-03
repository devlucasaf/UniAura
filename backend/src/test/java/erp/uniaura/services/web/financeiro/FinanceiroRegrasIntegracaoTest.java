package erp.uniaura.services.web.financeiro;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.services.common.financeiro.VerificarCobrancaSimuladaComponent;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

// --- FASE 3.2: REGRAS DO FINANCEIRO (STATUS, MULTA, CARTÃO, REMOÇÃO, COBRANÇA SIMULADA) ---
@TesteDeIntegracao
class FinanceiroRegrasIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    @Autowired
    private VerificarCobrancaSimuladaComponent verificarCobrancaSimuladaComponent;

    private ApiDeTeste api;
    private String tokenDoFinanceiro;
    private AlunoCriado aluno;
    private String tokenDoAluno;
    private String tokenDoAdmin;
    private int proximaCompetencia;

    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoFinanceiro = api.entrar(cenario.criarUsuario(TipoUsuario.FINANCEIRO).email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);
        tokenDoAdmin = api.entrar(cenario.criarUsuario(TipoUsuario.ADMIN).email(), CriadorDeCenario.SENHA);
        proximaCompetencia = 2030;
    }

    @AfterEach
    void restaurarSimulacao() {
        definirSimulacao(true);
    }

    private void definirSimulacao(boolean ativa) {
        Object alvo = AopTestUtils.getUltimateTargetObject(verificarCobrancaSimuladaComponent);

        ReflectionTestUtils.setField(alvo, "ativa", ativa);
    }

    private Map<String, Object> corpoDaMensalidade(String vencimento, Object status) {
        Map<String, Object> corpo = new HashMap<>();

        corpo.put("alunoUid", aluno.alunoUid());
        // --- UMA COMPETÊNCIA DIFERENTE A CADA CADASTRO: O SERVIÇO RECUSA DUAS MENSALIDADES DO MESMO ALUNO NA MESMA COMPETÊNCIA ---
        corpo.put("competencia", "%d-01".formatted(proximaCompetencia));
        proximaCompetencia = proximaCompetencia + 1;
        corpo.put("valor", new BigDecimal("1000.00"));
        corpo.put("vencimento", vencimento);
        corpo.put("descricao", "Mensalidade de teste");

        if (status != null) {
            corpo.put("status", status);
        }

        return corpo;
    }

    private Long cadastrar(LocalDate vencimento) {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade", corpoDaMensalidade(vencimento.toString(), null), tokenDoFinanceiro);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    private StatusMensalidade statusDa(Long uid) {
        return cenario.consultar("select m.status from Mensalidade m where m.uid = ?1", StatusMensalidade.class, uid);
    }

    private HttpStatus pagar(Long uid, String validadeDoCartao) {
        Map<String, Object> corpo = new HashMap<>();

        corpo.put("uid", uid);
        corpo.put("formaPagamento", "CARTAO");
        corpo.put("cartaoNumero", "4111111111111111");
        corpo.put("cartaoCvv", "123");
        corpo.put("cartaoValidade", validadeDoCartao);

        return HttpStatus.valueOf(api.post("registrarPagamentoDaMensalidade", corpo, tokenDoAluno).getStatusCode().value());
    }

    // =============== 3.2.1 STATUS NÃO VEM DO CLIENTE ===============

    @Test
    void cadastroIgnoraOStatusEnviadoENasceSempreComoPendente() {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade",
                corpoDaMensalidade(LocalDate.now().plusDays(10).toString(), "PAGA"), tokenDoFinanceiro);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(((Number) resposta.getBody().get("uid")).longValue()),
                "cadastrar uma mensalidade já como PAGA seria cobrar sem receber");
    }

    @Test
    void alteracaoNaoMudaOStatus() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));
        Map<String, Object> corpo = corpoDaMensalidade(LocalDate.now().plusDays(20).toString(), "PAGA");

        corpo.put("uid", uid);

        Assertions.assertEquals(HttpStatus.OK, api.post("alterarMensalidade", corpo, tokenDoFinanceiro).getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(uid));
    }

    @Test
    void mensalidadeCanceladaNaoPodeSerReaberta() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));

        Assertions.assertEquals(HttpStatus.OK, api.post("cancelarMensalidade", Map.of("uid", uid), tokenDoFinanceiro).getStatusCode());
        Assertions.assertEquals(StatusMensalidade.CANCELADA, statusDa(uid));

        Map<String, Object> corpo = corpoDaMensalidade(LocalDate.now().plusDays(20).toString(), "PENDENTE");

        corpo.put("uid", uid);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("alterarMensalidade", corpo, tokenDoFinanceiro).getStatusCode());
        Assertions.assertEquals(StatusMensalidade.CANCELADA, statusDa(uid));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, pagar(uid, "12/99"), "mensalidade cancelada não se paga");
    }

    @Test
    void mensalidadePagaNaoPodeSerCancelada() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));

        Assertions.assertEquals(HttpStatus.OK, pagar(uid, "12/99"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("cancelarMensalidade", Map.of("uid", uid), tokenDoFinanceiro).getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PAGA, statusDa(uid));
    }

    // =============== 3.2.2 MULTA PELA DATA DE VENCIMENTO ===============

    @Test
    void mensalidadeVencidaMasAindaPendenteJaPagaMulta() {
        Long uid = cadastrar(LocalDate.now().minusDays(10));

        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(uid), "o job de atraso ainda não passou");
        Assertions.assertEquals(HttpStatus.OK, pagar(uid, "12/99"));

        BigDecimal pago = cenario.consultar("select p.valorPago from Pagamento p where p.mensalidade.uid = ?1", BigDecimal.class, uid);

        Assertions.assertTrue(pago.compareTo(new BigDecimal("1000.00")) > 0, "vencida há 10 dias, paga mais que o valor cheio, mas pagou " + pago);
    }

    @Test
    void mensalidadeEmDiaNaoPagaMulta() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));

        Assertions.assertEquals(HttpStatus.OK, pagar(uid, "12/99"));
        Assertions.assertEquals(0, new BigDecimal("1000.00").compareTo(
                cenario.consultar("select p.valorPago from Pagamento p where p.mensalidade.uid = ?1", BigDecimal.class, uid)));
    }

    // =============== 3.2.3 BOLETO E PIX: SIMULAÇÃO ROTULADA E DESLIGÁVEL ===============

    @Test
    void boletoEPixSaemRotuladosComoSimulacaoENaoEmbutemOIdSequencial() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));
        Long idSequencial = cenario.consultar("select m.id from Mensalidade m where m.uid = ?1", Long.class, uid);

        ResponseEntity<Map<String, Object>> boleto = api.get("obterBoletoDaMensalidade", Map.of("uid", uid), tokenDoAluno);
        ResponseEntity<Map<String, Object>> pix = api.get("obterPixDaMensalidade", Map.of("uid", uid), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.OK, boleto.getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, pix.getStatusCode());
        Assertions.assertEquals(Boolean.TRUE, boleto.getBody().get("simulacao"));
        Assertions.assertEquals(Boolean.TRUE, pix.getBody().get("simulacao"));
        Assertions.assertFalse(String.valueOf(pix.getBody().get("payload")).contains("%06d".formatted(idSequencial)),
                "o payload do Pix não pode carregar o id sequencial do banco");
        Assertions.assertFalse(String.valueOf(boleto.getBody().get("codigoBarras")).contains("%010d".formatted(idSequencial)),
                "o código de barras não pode carregar o id sequencial do banco");
    }

    @Test
    void foraDoAmbienteLocalBoletoEPixFicamIndisponiveis() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));

        definirSimulacao(false);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.get("obterBoletoDaMensalidade", Map.of("uid", uid), tokenDoAluno).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.get("obterPixDaMensalidade", Map.of("uid", uid), tokenDoAluno).getStatusCode());
    }

    // =============== 3.2.4 CARTÃO ===============

    @Test
    void cartaoVencidoEhRecusado() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));
        YearMonth mesPassado = YearMonth.now().minusMonths(1);
        String vencido = "%02d/%02d".formatted(mesPassado.getMonthValue(), mesPassado.getYear() % 100);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, pagar(uid, vencido));
        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(uid));
    }

    @Test
    void cartaoQueVenceNoMesAtualAindaEhAceito() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));
        YearMonth agora = YearMonth.now();

        Assertions.assertEquals(HttpStatus.OK, pagar(uid, "%02d/%02d".formatted(agora.getMonthValue(), agora.getYear() % 100)));
    }

    @Test
    void validadeComMesInvalidoOuFormatoErradoEhRecusada() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, pagar(uid, "13/30"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, pagar(uid, "00/30"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, pagar(uid, "12/2030"), "o formato anunciado é MM/AA");
    }

    // =============== 3.2.5 REMOÇÃO ===============

    private long auditoriasDeExclusaoDaMensalidade() {
        return cenario.consultar("select count(l) from LogAuditoria l where l.acao = 'MENSALIDADE_REMOVIDA'", Long.class);
    }

    @Test
    void removerMensalidadePendenteFuncionaEFicaAuditado() {
        Long uid = cadastrar(LocalDate.now().plusDays(10));
        long antes = auditoriasDeExclusaoDaMensalidade();

        Assertions.assertEquals(HttpStatus.OK, api.post("removerMensalidade", Map.of("uid", uid), tokenDoAdmin).getStatusCode());
        Assertions.assertEquals(antes + 1, auditoriasDeExclusaoDaMensalidade(), "a remoção precisa deixar rastro na auditoria");
    }

    @Test
    void soMensalidadePendenteSemPagamentoPodeSerRemovida() {
        Long atrasada = cadastrar(LocalDate.now().minusDays(10));

        cenario.definirStatusDaMensalidade(atrasada, StatusMensalidade.ATRASADA);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("removerMensalidade", Map.of("uid", atrasada), tokenDoAdmin).getStatusCode(),
                "mensalidade atrasada é dívida: se remove cancelando, não apagando");

        Long cancelada = cadastrar(LocalDate.now().plusDays(10));

        api.post("cancelarMensalidade", Map.of("uid", cancelada), tokenDoFinanceiro);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("removerMensalidade", Map.of("uid", cancelada), tokenDoAdmin).getStatusCode());
    }
}
