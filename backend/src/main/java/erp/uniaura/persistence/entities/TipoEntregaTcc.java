package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoEntregaTcc {
    PROJETO,
    PARCIAL,
    VERSAO_FINAL;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO DE ENTREGA DO TCC A PARTIR DO ID GRAVADO ---
    public static Optional<TipoEntregaTcc> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
