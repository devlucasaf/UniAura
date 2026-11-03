package erp.uniaura.services.web.contato.pesquisarMensagensDeContato.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PesquisarMensagensDeContatoParamsV1 {

    @Schema(description = "true traz só as respondidas, false só as pendentes; sem valor, traz todas")
    private Boolean respondida;

    @Schema(description = "Filtra pelo assunto: MATRICULA, SECRETARIA, FINANCEIRO, COORDENACAO, BIBLIOTECA, OUVIDORIA ou OUTROS; sem valor, traz todos")
    @Pattern(regexp = "MATRICULA|SECRETARIA|FINANCEIRO|COORDENACAO|BIBLIOTECA|OUVIDORIA|OUTROS", message = "Assunto inválido.")
    private String assunto;

    @Schema(description = "Posição do primeiro registro, a partir de 0", defaultValue = "0")
    @Min(value = 0, message = "A posição inicial não pode ser negativa.")
    private Integer de = 0;

    @Schema(description = "Quantidade de registros, de 1 a 100", defaultValue = "20")
    @Min(value = 1, message = "A quantidade deve ser de pelo menos 1.")
    @Max(value = 100, message = "A quantidade deve ser de no máximo 100.")
    private Integer qtd = 20;

    @Schema(description = "Ordenação: sinal + (crescente) ou - (decrescente) seguido do campo (criadoEm, nome, assunto, respondidaEm). Ex.: -criadoEm", defaultValue = "-criadoEm")
    @Pattern(regexp = "[+-](criadoEm|nome|assunto|respondidaEm)", message = "Ordenação inválida. Use, por exemplo, -criadoEm ou +nome.")
    private String ordem = "-criadoEm";
}
