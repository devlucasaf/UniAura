package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusTcc {
    EM_ANDAMENTO,
    AGUARDANDO_BANCA,
    APROVADO,
    REPROVADO,
    CANCELADO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO TCC A PARTIR DO ID GRAVADO ---
    public static Optional<StatusTcc> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
