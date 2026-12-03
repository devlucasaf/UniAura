package erp.uniaura.services.web.financeiro;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.UsuarioCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@TesteDeIntegracao
class FinanceiroIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoFinanceiro;
    private AlunoCriado aluno;
    private String tokenDoAluno;

    // --- MONTA O CENÁRIO COM USUÁRIO FINANCEIRO E ALUNO AUTENTICADOS ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);

        UsuarioCriado financeiro = cenario.criarUsuario(TipoUsuario.FINANCEIRO);

        tokenDoFinanceiro = api.entrar(financeiro.email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);
    }

    // --- CADASTRA UMA MENSALIDADE PARA O ALUNO E DEVOLVE O UID ---
    private Long cadastrarMensalidade(StatusMensalidade status, LocalDate vencimento, String valor) {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade", Map.of(
                "alunoUid", aluno.alunoUid(),
                "competencia", "2026-03",
                "valor", new BigDecimal(valor),
                "vencimento", vencimento.toString(),
                "descricao", "Mensalidade de teste"), tokenDoFinanceiro);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        Long uid = ((Number) resposta.getBody().get("uid")).longValue();

        // --- O STATUS NÃO VEM MAIS DO CLIENTE (A MENSALIDADE NASCE PENDENTE): O CENÁRIO DO TESTE DEFINE O STATUS DIRETO NO BANCO ---
        cenario.definirStatusDaMensalidade(uid, status);

        return uid;
    }

    // --- CONSULTA O STATUS ATUAL DA MENSALIDADE ---
    private StatusMensalidade statusDa(Long mensalidadeUid) {
        return cenario.consultar("select m.status from Mensalidade m where m.uid = ?1", StatusMensalidade.class, mensalidadeUid);
    }

    // --- CONTA OS PAGAMENTOS VINCULADOS À MENSALIDADE ---
    private Long pagamentosDa(Long mensalidadeUid) {
        return cenario.consultar("select count(p) from Pagamento p where p.mensalidade.uid = ?1", Long.class, mensalidadeUid);
    }

    // --- ALUNO PAGA A PRÓPRIA MENSALIDADE E ELA FICA PAGA ---
    @Test
    void alunoPagaAPropriaMensalidadeEElaFicaPaga() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.PENDENTE, LocalDate.now().plusDays(10), "500.00");

        ResponseEntity<Map<String, Object>> resposta = api.post("registrarPagamentoDaMensalidade",
                Map.of("uid", mensalidade, "formaPagamento", "PIX"), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PAGA, statusDa(mensalidade));
        Assertions.assertEquals(1L, pagamentosDa(mensalidade));
    }

    // --- MENSALIDADE PAGA NÃO PODE SER PAGA DE NOVO ---
    @Test
    void mensalidadePagaNaoPodeSerPagaDeNovo() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.PENDENTE, LocalDate.now().plusDays(10), "500.00");
        Map<String, Object> pedido = Map.of("uid", mensalidade, "formaPagamento", "PIX");

        Assertions.assertEquals(HttpStatus.OK, api.post("registrarPagamentoDaMensalidade", pedido, tokenDoAluno).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("registrarPagamentoDaMensalidade", pedido, tokenDoAluno).getStatusCode());
        Assertions.assertEquals(1L, pagamentosDa(mensalidade));
    }

    // --- MENSALIDADE CANCELADA NÃO PODE SER PAGA ---
    @Test
    void mensalidadeCanceladaNaoPodeSerPaga() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.CANCELADA, LocalDate.now().plusDays(10), "500.00");

        ResponseEntity<Map<String, Object>> resposta = api.post("registrarPagamentoDaMensalidade",
                Map.of("uid", mensalidade, "formaPagamento", "PIX"), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        Assertions.assertEquals(0L, pagamentosDa(mensalidade));
    }

    // --- ALUNO NÃO PAGA MENSALIDADE DE OUTRO ALUNO ---
    @Test
    void alunoNaoPagaMensalidadeDeOutroAluno() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.PENDENTE, LocalDate.now().plusDays(10), "500.00");
        AlunoCriado outro = cenario.criarAluno();
        String tokenDoOutro = api.entrar(outro.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> resposta = api.post("registrarPagamentoDaMensalidade",
                Map.of("uid", mensalidade, "formaPagamento", "PIX"), tokenDoOutro);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(mensalidade));
    }

    // --- PAGAMENTO COM CARTÃO EXIGE NÚMERO, VALIDADE E CVV ---
    @Test
    void pagamentoComCartaoExigeNumeroValidadeECvv() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.PENDENTE, LocalDate.now().plusDays(10), "500.00");

        ResponseEntity<Map<String, Object>> resposta = api.post("registrarPagamentoDaMensalidade",
                Map.of("uid", mensalidade, "formaPagamento", "CARTAO"), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        Assertions.assertEquals(StatusMensalidade.PENDENTE, statusDa(mensalidade));
    }

    // --- PAGAMENTO DE MENSALIDADE ATRASADA COBRA A MULTA ---
    @Test
    void pagamentoDeMensalidadeAtrasadaCobraAMulta() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.ATRASADA, LocalDate.now().minusDays(10), "1000.00");

        Assertions.assertEquals(HttpStatus.OK, api.post("registrarPagamentoDaMensalidade",
                Map.of("uid", mensalidade, "formaPagamento", "PIX"), tokenDoAluno).getStatusCode());

        BigDecimal multa = cenario.consultar("select p.valorMulta from Pagamento p where p.mensalidade.uid = ?1", BigDecimal.class, mensalidade);
        BigDecimal pago = cenario.consultar("select p.valorPago from Pagamento p where p.mensalidade.uid = ?1", BigDecimal.class, mensalidade);

        Assertions.assertEquals(0, new BigDecimal("23.30").compareTo(multa));
        Assertions.assertEquals(0, new BigDecimal("1023.30").compareTo(pago));
    }

    // --- ALUNO NÃO CADASTRA MENSALIDADE ---
    @Test
    void alunoNaoCadastraMensalidade() {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade", Map.of(
                "alunoUid", aluno.alunoUid(),
                "competencia", "2026-04",
                "valor", new BigDecimal("100.00"),
                "vencimento", LocalDate.now().plusDays(5).toString()), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    // --- CADASTRO SEM TOKEN RETORNA 401 ---
    @Test
    void cadastroSemTokenDa401() {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade", Map.of(
                "alunoUid", aluno.alunoUid(),
                "competencia", "2026-04",
                "valor", new BigDecimal("100.00"),
                "vencimento", LocalDate.now().plusDays(5).toString()), null);

        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, resposta.getStatusCode());
    }

    // --- CORPO INVÁLIDO SEM TOKEN AINDA RECEBE 422 EM VEZ DE 401 ---
    @Test
    void corpoInvalidoSemTokenAindaRecebe422EmVezDe401() {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarMensalidade", Map.of("alunoUid", aluno.alunoUid()), null);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }

    // --- CADASTRO AINDA ACEITA STATUS PAGA NO PARAMS ---
    @Test
    void cadastroAindaAceitaStatusPagaNoParams() {
        Long mensalidade = cadastrarMensalidade(StatusMensalidade.PAGA, LocalDate.now().plusDays(10), "500.00");

        Assertions.assertTrue(statusDa(mensalidade) == StatusMensalidade.PAGA);
        Assertions.assertEquals(0L, pagamentosDa(mensalidade));
    }
}
