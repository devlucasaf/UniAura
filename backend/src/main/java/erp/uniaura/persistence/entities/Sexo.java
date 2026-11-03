package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum Sexo {
    MASCULINO,
    FEMININO,
    OUTRO,
    PREFIRO_NAO_INFORMAR;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA O SEXO A PARTIR DO ID GRAVADO ---
    public static Optional<Sexo> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
