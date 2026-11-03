package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoNotificacao {
    GERAL,
    BIBLIOTECA,
    FINANCEIRO,
    ACADEMICO,
    OUVIDORIA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO A PARTIR DO ID GRAVADO ---
    public static Optional<TipoNotificacao> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
