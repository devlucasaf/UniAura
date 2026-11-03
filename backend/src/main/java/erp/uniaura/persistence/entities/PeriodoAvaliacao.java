package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum PeriodoAvaliacao {
    BIMESTRE_1,
    BIMESTRE_2,
    BIMESTRE_3,
    BIMESTRE_4,
    RECUPERACAO_FINAL;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O PERÍODO DE AVALIAÇÃO A PARTIR DO ID GRAVADO ---
    public static Optional<PeriodoAvaliacao> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
