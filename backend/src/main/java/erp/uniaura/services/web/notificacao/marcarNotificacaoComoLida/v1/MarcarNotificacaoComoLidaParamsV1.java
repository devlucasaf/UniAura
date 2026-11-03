package erp.uniaura.services.web.notificacao.marcarNotificacaoComoLida.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarcarNotificacaoComoLidaParamsV1 {

    @Schema(description = "Identificador público da notificação")
    @NotNull(message = "O uid da notificação é obrigatório.")
    private Long uid;
}
