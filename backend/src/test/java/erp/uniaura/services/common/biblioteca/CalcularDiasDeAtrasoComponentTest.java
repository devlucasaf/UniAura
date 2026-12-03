package erp.uniaura.services.common.biblioteca;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;


class CalcularDiasDeAtrasoComponentTest {

    private final CalcularDiasDeAtrasoComponent componente = new CalcularDiasDeAtrasoComponent();
    private final LocalDateTime previsto = LocalDateTime.of(2026, 3, 10, 18, 0);

    // --- DEVOLVER NO PRAZO NÃO TEM ATRASO ---
    @Test
    void devolverNoPrazoNaoTemAtraso() {
        Assertions.assertEquals(0, componente.calcular(previsto, previsto));
    }

    // --- DEVOLVER ANTES DO PRAZO NÃO TEM ATRASO ---
    @Test
    void devolverAntesDoPrazoNaoTemAtraso() {
        Assertions.assertEquals(0, componente.calcular(previsto, previsto.minusDays(3)));
    }

    // --- UMA HORA DE ATRASO CONTA UM DIA ---
    @Test
    void umaHoraDeAtrasoContaUmDia() {
        Assertions.assertEquals(1, componente.calcular(previsto, previsto.plusHours(1)));
    }

    // --- VINTE E QUATRO HORAS EXATAS CONTAM UM DIA ---
    @Test
    void vinteQuatroHorasExatasContamUmDia() {
        Assertions.assertEquals(1, componente.calcular(previsto, previsto.plusHours(24)));
    }

    // --- VINTE E CINCO HORAS CONTAM DOIS DIAS ---
    @Test
    void vinteCincoHorasContamDoisDias() {
        Assertions.assertEquals(2, componente.calcular(previsto, previsto.plusHours(25)));
    }

    // --- TRÊS DIAS EXATOS CONTAM TRÊS DIAS ---
    @Test
    void tresDiasExatosContamTresDias() {
        Assertions.assertEquals(3, componente.calcular(previsto, previsto.plusDays(3)));
    }

    // --- MINUTOS ALÉM DE VINTE E QUATRO HORAS SÃO DESCARTADOS ---
    @Test
    void minutosAlemDeVinteQuatroHorasSaoDescartados() {
        Assertions.assertEquals(1, componente.calcular(previsto, previsto.plusHours(24).plusMinutes(30)));
    }
}
