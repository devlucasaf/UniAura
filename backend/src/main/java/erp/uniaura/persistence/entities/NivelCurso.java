package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum NivelCurso {
    FUNDAMENTAL,
    MEDIO,
    TECNICO,
    SUPERIOR;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O NÍVEL DO CURSO A PARTIR DO ID GRAVADO ---
    public static Optional<NivelCurso> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
