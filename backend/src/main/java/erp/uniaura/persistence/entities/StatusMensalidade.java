package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusMensalidade {
    PENDENTE,
    PAGA,
    ATRASADA,
    CANCELADA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DA MENSALIDADE A PARTIR DO ID GRAVADO ---
    public static Optional<StatusMensalidade> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
