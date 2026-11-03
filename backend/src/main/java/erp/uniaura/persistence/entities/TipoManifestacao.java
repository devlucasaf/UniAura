package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoManifestacao {
    RECLAMACAO,
    DENUNCIA,
    SUGESTAO,
    ELOGIO,
    SOLICITACAO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO DE MANIFESTAÇÃO A PARTIR DO ID GRAVADO ---
    public static Optional<TipoManifestacao> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
