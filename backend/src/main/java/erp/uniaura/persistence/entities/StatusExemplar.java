package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusExemplar {
    DISPONIVEL,
    EMPRESTADO,
    RESERVADO,
    MANUTENCAO,
    PERDIDO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO EXEMPLAR A PARTIR DO ID GRAVADO ---
    public static Optional<StatusExemplar> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
