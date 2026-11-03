package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoMaterial {
    PDF,
    VIDEO,
    LINK,
    APRESENTACAO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO DE MATERIAL A PARTIR DO ID GRAVADO ---
    public static Optional<TipoMaterial> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
