package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum EstadoCivil {
    SOLTEIRO,
    CASADO,
    DIVORCIADO,
    VIUVO,
    UNIAO_ESTAVEL;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O ESTADO CIVIL A PARTIR DO ID GRAVADO ---
    public static Optional<EstadoCivil> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
