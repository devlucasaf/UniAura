package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum TipoCertificado {
    DECLARACAO_MATRICULA,
    HISTORICO_ESCOLAR,
    CERTIFICADO_CONCLUSAO;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O TIPO DE CERTIFICADO A PARTIR DO ID GRAVADO ---
    public static Optional<TipoCertificado> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
