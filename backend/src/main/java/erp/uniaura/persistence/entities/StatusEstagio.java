package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusEstagio {
    EM_ANDAMENTO,
    CONCLUIDO,
    TRANCADO,
    CANCELADO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO ESTÁGIO A PARTIR DO ID GRAVADO ---
    public static Optional<StatusEstagio> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
