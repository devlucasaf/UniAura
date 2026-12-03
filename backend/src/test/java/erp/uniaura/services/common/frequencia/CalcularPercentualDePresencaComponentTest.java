package erp.uniaura.services.common.frequencia;

import erp.uniaura.persistence.entities.Frequencia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


class CalcularPercentualDePresencaComponentTest {

    private final CalcularPercentualDePresencaComponent componente = new CalcularPercentualDePresencaComponent();

    // --- MONTA UMA LISTA DE FREQUÊNCIAS A PARTIR DOS VALORES DE PRESENÇA ---
    private List<Frequencia> frequencias(Boolean... presencas) {
        List<Frequencia> lista = new ArrayList<>();

        for (Boolean presente : presencas) {
            Frequencia frequencia = new Frequencia();

            frequencia.setPresente(presente);
            lista.add(frequencia);
        }

        return lista;
    }

    // --- SEM AULAS NÃO HÁ PRESENÇA NEM FALTA ---
    @Test
    void semAulasNaoTemPresencaNemFalta() {
        PercentualDePresenca resultado = componente.calcular(List.of());

        Assertions.assertEquals(0, resultado.totalAulas());
        Assertions.assertEquals(0, resultado.faltas());
        Assertions.assertEquals(new BigDecimal("0.00"), resultado.percentual());
    }

    // --- TRÊS PRESENÇAS EM QUATRO AULAS DÃO SETENTA E CINCO POR CENTO ---
    @Test
    void tresPresencasEmQuatroAulasDaSetentaECincoPorCento() {
        PercentualDePresenca resultado = componente.calcular(frequencias(true, true, true, false));

        Assertions.assertEquals(4, resultado.totalAulas());
        Assertions.assertEquals(3, resultado.presencas());
        Assertions.assertEquals(1, resultado.faltas());
        Assertions.assertEquals(new BigDecimal("75.00"), resultado.percentual());
    }

    // --- UMA PRESENÇA EM TRÊS AULAS ARREDONDA PARA 33,33% ---
    @Test
    void umaPresencaEmTresAulasArredondaParaTrintaETresVirgulaTrintaETres() {
        PercentualDePresenca resultado = componente.calcular(frequencias(true, false, false));

        Assertions.assertEquals(new BigDecimal("33.33"), resultado.percentual());
    }

    // --- TODAS AS FALTAS DÃO ZERO POR CENTO ---
    @Test
    void todasAsFaltasDaoZero() {
        PercentualDePresenca resultado = componente.calcular(frequencias(false, false));

        Assertions.assertEquals(2, resultado.faltas());
        Assertions.assertEquals(new BigDecimal("0.00"), resultado.percentual());
    }

    // --- PRESENÇA NULA CONTA COMO FALTA (SÓ TRUE CONTA COMO PRESENÇA) ---
    @Test
    void presencaNulaContaComoFalta() {
        PercentualDePresenca resultado = componente.calcular(frequencias(true, null));

        Assertions.assertEquals(1, resultado.faltas());
        Assertions.assertEquals(new BigDecimal("50.00"), resultado.percentual());
    }
}
