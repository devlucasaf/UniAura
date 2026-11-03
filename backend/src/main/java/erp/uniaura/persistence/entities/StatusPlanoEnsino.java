package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;
import java.util.Set;

public enum StatusPlanoEnsino {
    RASCUNHO,
    SUBMETIDO,
    DEVOLVIDO,
    APROVADO,
    REPROVADO;

    private static final Set<StatusPlanoEnsino> FINAIS = Set.of(APROVADO, REPROVADO);
    private static final Set<StatusPlanoEnsino> EDITAVEIS = Set.of(RASCUNHO, DEVOLVIDO);

    // --- INDICA SE O STATUS É FINAL ---
    public boolean isFinal() {
        return FINAIS.contains(this);
    }

    // --- INDICA SE O PLANO AINDA PODE SER EDITADO ---
    public boolean isEditavel() {
        return EDITAVEIS.contains(this);
    }

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DO PLANO DE ENSINO A PARTIR DO ID GRAVADO ---
    public static Optional<StatusPlanoEnsino> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
