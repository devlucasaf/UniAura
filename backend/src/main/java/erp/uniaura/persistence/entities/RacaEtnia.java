package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum RacaEtnia {
    BRANCA,
    PRETA,
    PARDA,
    AMARELA,
    INDIGENA,
    NAO_DECLARADA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA A RAÇA/ETNIA A PARTIR DO ID GRAVADO ---
    public static Optional<RacaEtnia> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
