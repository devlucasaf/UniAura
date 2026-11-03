package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum CategoriaAtividadeComplementar {
    ENSINO,
    PESQUISA,
    EXTENSAO,
    EVENTOS,
    CULTURA,
    VOLUNTARIADO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O VALOR A PARTIR DO ID GRAVADO ---
    public static Optional<CategoriaAtividadeComplementar> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
