package erp.uniaura.services.web.atividadeComplementar.removerAtividadeComplementar.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoverAtividadeComplementarParamsV1 {

    @Schema(description = "Identificador público da atividade a removerAluno")
    @NotNull(message = "O uid da atividade é obrigatório.")
    private Long uid;
}
