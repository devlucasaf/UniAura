package erp.uniaura.persistence.entities;

import java.util.Optional;
import java.util.stream.Stream;

public enum FormaPagamento {
    BOLETO,
    CARTAO,
    PIX;

    // --- TEXTO GRAVADO NO BANCO ---
    public String getId() {
        return name();
    }

    // --- RECUPERA A FORMA DE PAGAMENTO A PARTIR DO ID GRAVADO ---
    public static Optional<FormaPagamento> getEnum(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(valor -> valor.getId().equals(id)).findFirst();
    }
}
