package erp.uniaura.services.common.financeiro;

import erp.uniaura.persistence.entities.Mensalidade;
import erp.uniaura.persistence.entities.StatusMensalidade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.math.BigDecimal;
import java.time.LocalDate;


class CalcularMultaDaMensalidadeComponentTest {

    private final CalcularMultaDaMensalidadeComponent componente = new CalcularMultaDaMensalidadeComponent();

    // --- CRIA UMA MENSALIDADE PARA OS TESTES ---
    private Mensalidade mensalidade(StatusMensalidade status, LocalDate vencimento, String valor) {
        Mensalidade mensalidade = new Mensalidade();

        mensalidade.setStatus(status);
        mensalidade.setVencimento(vencimento);
        mensalidade.setValor(new BigDecimal(valor));

        return mensalidade;
    }

    // --- MENSALIDADE PENDENTE NÃO TEM MULTA ---
    @Test
    void mensalidadePendenteNaoTemMulta() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.PENDENTE, LocalDate.now().plusDays(5), "1000.00");

        Assertions.assertEquals(new BigDecimal("0.00"), componente.calcular(mensalidade));
    }

    // --- MENSALIDADE PAGA NÃO TEM MULTA ---
    @Test
    void mensalidadePagaNaoTemMulta() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.PAGA, LocalDate.now().minusDays(30), "1000.00");

        Assertions.assertEquals(new BigDecimal("0.00"), componente.calcular(mensalidade));
    }

    // --- ATRASADA VENCIDA HÁ DEZ DIAS PAGA 2% MAIS JUROS ---
    @Test
    void atrasadaVencidaHaDezDiasPagaDoisPorCentoMaisJuros() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.ATRASADA, LocalDate.now().minusDays(10), "1000.00");

        Assertions.assertEquals(new BigDecimal("23.30"), componente.calcular(mensalidade));
    }

    // --- VALOR TOTAL SOMA A MULTA AO VALOR DA MENSALIDADE ---
    @Test
    void valorTotalSomaAMultaAoValorDaMensalidade() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.ATRASADA, LocalDate.now().minusDays(10), "1000.00");

        Assertions.assertEquals(new BigDecimal("1023.30"), componente.calcularValorTotal(mensalidade));
    }

    // --- FASE 3.2: A MULTA SEGUE A DATA DE VENCIMENTO, NÃO O STATUS. O JOB QUE MARCA "ATRASADA" RODA UMA VEZ POR DIA; ATÉ ELE PASSAR, UMA VENCIDA AINDA É "PENDENTE" ---
    @Test
    void pendenteJaVencidaTemMultaPelaDataMesmoAntesDoJob() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.PENDENTE, LocalDate.now().minusDays(10), "1000.00");

        Assertions.assertEquals(new BigDecimal("23.30"), componente.calcular(mensalidade));
    }

    // --- ATRASADA COM VENCIMENTO NO FUTURO (ERRO DE CADASTRO) NÃO TEM O QUE COBRAR: SEM DIAS DE ATRASO, SEM MULTA ---
    @Test
    void atrasadaComVencimentoFuturoNaoPagaMulta() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.ATRASADA, LocalDate.now().plusDays(3), "1000.00");

        Assertions.assertEquals(new BigDecimal("0.00"), componente.calcular(mensalidade));
    }

    // --- VENCIMENTO HOJE AINDA NÃO É ATRASO ---
    @Test
    void vencendoHojeNaoTemMulta() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.PENDENTE, LocalDate.now(), "1000.00");

        Assertions.assertEquals(new BigDecimal("0.00"), componente.calcular(mensalidade));
    }

    // --- CANCELADA NÃO TEM MAIS O QUE COBRAR, MESMO VENCIDA ---
    @Test
    void canceladaVencidaNaoTemMulta() {
        Mensalidade mensalidade = mensalidade(StatusMensalidade.CANCELADA, LocalDate.now().minusDays(10), "1000.00");

        Assertions.assertEquals(new BigDecimal("0.00"), componente.calcular(mensalidade));
    }
}
