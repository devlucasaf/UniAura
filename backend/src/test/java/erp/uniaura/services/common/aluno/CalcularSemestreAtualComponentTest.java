package erp.uniaura.services.common.aluno;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDate;

class CalcularSemestreAtualComponentTest {

    private final CalcularSemestreAtualComponent componente = new CalcularSemestreAtualComponent();

    // --- SEM DATA DE INGRESSO RETORNA O PRIMEIRO SEMESTRE ---
    @Test
    void semDataDeIngressoEhOPrimeiroSemestre() {
        Assertions.assertEquals(1, componente.calcular(null));
    }

    // --- INGRESSO HOJE RETORNA O PRIMEIRO SEMESTRE ---
    @Test
    void ingressoHojeEhOPrimeiroSemestre() {
        Assertions.assertEquals(1, componente.calcular(LocalDate.now()));
    }

    // --- INGRESSO HÁ UM ANO RETORNA O TERCEIRO SEMESTRE ---
    @Test
    void ingressoHaUmAnoEhOTerceiroSemestre() {
        Assertions.assertEquals(3, componente.calcular(LocalDate.now().minusYears(1)));
    }

    // --- INGRESSO HÁ DOIS ANOS RETORNA O QUINTO SEMESTRE ---
    @Test
    void ingressoHaDoisAnosEhOQuintoSemestre() {
        Assertions.assertEquals(5, componente.calcular(LocalDate.now().minusYears(2)));
    }

    // --- O SEMESTRE PODE PASSAR DA DURAÇÃO DO CURSO ---
    @Test
    void ingressoHaDezAnosPassaDoVigesimoSemestre() {
        Assertions.assertEquals(21, componente.calcular(LocalDate.now().minusYears(10)));
    }

    // --- INGRESSO NO FUTURO NUNCA RETORNA MENOS QUE UM ---
    @Test
    void ingressoNoFuturoNuncaDaMenosQueUm() {
        Assertions.assertEquals(1, componente.calcular(LocalDate.now().plusYears(1)));
    }
}
