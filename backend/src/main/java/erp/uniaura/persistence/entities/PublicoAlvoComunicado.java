package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum PublicoAlvoComunicado {
    TODOS,
    ALUNOS,
    PROFESSORES,
    TURMA;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O PÚBLICO-ALVO A PARTIR DO ID GRAVADO ---
    public static Optional<PublicoAlvoComunicado> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
