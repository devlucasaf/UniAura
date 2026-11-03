package erp.uniaura.services.web.atividadeComplementar.registrarAtividadeComplementar.v1;

import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarAtividadeComplementarParamsV1 {

    @Schema(description = "O que foi feito, com local e período")
    @NotBlank(message = "A descrição é obrigatória.")
    @Size(min = 5, max = 300, message = "A descrição deve ter entre 5 e 300 caracteres.")
    private String descricao;

    @Schema(description = "Categoria: ENSINO, PESQUISA, EXTENSAO, EVENTOS, CULTURA ou VOLUNTARIADO")
    @NotNull(message = "A categoria é obrigatória.")
    private CategoriaAtividadeComplementar categoria;

    @Schema(description = "Horas da atividade, de 1 a 140")
    @NotNull(message = "As horas são obrigatórias.")
    @Min(value = 1, message = "As horas devem ser de pelo menos 1.")
    @Max(value = 140, message = "As horas devem ser de no máximo 140.")
    private Integer horas;
}
