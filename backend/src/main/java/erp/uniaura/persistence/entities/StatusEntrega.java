package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusEntrega {
    PENDENTE,
    ENTREGUE,
    AVALIADA,
    ATRASADA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DA ENTREGA A PARTIR DO ID GRAVADO ---
    public static Optional<StatusEntrega> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
