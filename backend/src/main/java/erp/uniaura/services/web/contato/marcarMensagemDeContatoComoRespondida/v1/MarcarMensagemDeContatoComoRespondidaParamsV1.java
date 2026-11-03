package erp.uniaura.services.web.contato.marcarMensagemDeContatoComoRespondida.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarcarMensagemDeContatoComoRespondidaParamsV1 {

    @Schema(description = "Identificador público da mensagem")
    @NotNull(message = "O uid da mensagem é obrigatório.")
    private Long uid;
}
