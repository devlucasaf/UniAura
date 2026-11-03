package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusAluno {
    ATIVO,
    TRANCADO,
    FORMADO,
    EVADIDO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO ALUNO A PARTIR DO ID GRAVADO ---
    public static Optional<StatusAluno> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
