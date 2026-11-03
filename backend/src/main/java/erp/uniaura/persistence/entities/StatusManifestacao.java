package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;
import java.util.Set;

public enum StatusManifestacao {

    ABERTA,
    EM_APURACAO,
    RESPONDIDA,
    ENCERRADA,
    ARQUIVADA;

    private static final Set<StatusManifestacao> FINAIS = Set.of(ENCERRADA, ARQUIVADA);

    // --- INDICA SE O STATUS É FINAL ---
    public boolean isFinal() {
        return FINAIS.contains(this);
    }

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O STATUS DA MANIFESTAÇÃO A PARTIR DO ID GRAVADO ---
    public static Optional<StatusManifestacao> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
