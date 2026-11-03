package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusReserva {
    AGUARDANDO,
    ATENDIDA,
    EXPIRADA,
    CANCELADA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DA RESERVA A PARTIR DO ID GRAVADO ---
    public static Optional<StatusReserva> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
