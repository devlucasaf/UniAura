package erp.uniaura.services.web.financeiro.cancelarMensalidade.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelarMensalidadeParamsV1 {

    @Schema(description = "Identificador público da mensalidade a cancelar")
    @NotNull(message = "O uid da mensalidade é obrigatório.")
    private Long uid;
}
