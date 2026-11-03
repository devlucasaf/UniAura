package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum StatusRelatorioEstagio {
    PENDENTE,
    APROVADO,
    REJEITADO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO RELATÓRIO DE ESTÁGIO A PARTIR DO ID GRAVADO ---
    public static Optional<StatusRelatorioEstagio> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
