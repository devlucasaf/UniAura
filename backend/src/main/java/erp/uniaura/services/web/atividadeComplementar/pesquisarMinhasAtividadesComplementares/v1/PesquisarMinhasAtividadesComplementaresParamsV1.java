package erp.uniaura.services.web.atividadeComplementar.pesquisarMinhasAtividadesComplementares.v1;

import erp.uniaura.persistence.entities.StatusAtividadeComplementar;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PesquisarMinhasAtividadesComplementaresParamsV1 {

    @Schema(description = "Filtra pelo status; sem valor, traz todas")
    private StatusAtividadeComplementar status;

    @Schema(description = "Posição do primeiro registro, a partir de 0", defaultValue = "0")
    @Min(value = 0, message = "A posição inicial não pode ser negativa.")
    private Integer de = 0;

    @Schema(description = "Quantidade de registros, de 1 a 100", defaultValue = "50")
    @Min(value = 1, message = "A quantidade deve ser de pelo menos 1.")
    @Max(value = 100, message = "A quantidade deve ser de no máximo 100.")
    private Integer qtd = 50;

    @Schema(description = "Ordenação: sinal + (crescente) ou - (decrescente) seguido do campo (criadoEm, horas, categoria, status). Ex.: -criadoEm", defaultValue = "-criadoEm")
    @Pattern(regexp = "[+-](criadoEm|horas|categoria|status)", message = "Ordenação inválida. Use, por exemplo, -criadoEm ou +horas.")
    private String ordem = "-criadoEm";
}
