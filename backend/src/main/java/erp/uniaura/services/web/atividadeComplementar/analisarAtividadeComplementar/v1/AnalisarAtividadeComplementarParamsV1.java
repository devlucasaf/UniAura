package erp.uniaura.services.web.atividadeComplementar.analisarAtividadeComplementar.v1;

import erp.uniaura.persistence.entities.StatusAtividadeComplementar;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnalisarAtividadeComplementarParamsV1 {

    @Schema(description = "Identificador público da atividade analisada")
    @NotNull(message = "O uid da atividade é obrigatório.")
    private Long uid;

    @Schema(description = "Decisão: APROVADA ou RECUSADA")
    @NotNull(message = "A decisão é obrigatória.")
    private StatusAtividadeComplementar decisao;

    @Schema(description = "Motivo da recusa; obrigatório quando a decisão é RECUSADA")
    @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres.")
    private String motivo;
}
