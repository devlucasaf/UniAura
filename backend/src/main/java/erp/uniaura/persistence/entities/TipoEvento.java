package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoEvento {
    PROVA,
    FERIADO,
    MATRICULA,
    RECESSO,
    EVENTO,
    OUTRO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO DE EVENTO A PARTIR DO ID GRAVADO ---
    public static Optional<TipoEvento> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
