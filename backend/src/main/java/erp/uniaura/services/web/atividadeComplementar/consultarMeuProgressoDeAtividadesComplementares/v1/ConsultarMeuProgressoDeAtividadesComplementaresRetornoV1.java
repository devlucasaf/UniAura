package erp.uniaura.services.web.atividadeComplementar.consultarMeuProgressoDeAtividadesComplementares.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ConsultarMeuProgressoDeAtividadesComplementaresRetornoV1 {

    @Schema(description = "Horas exigidas para concluir o curso")
    private Integer horasExigidas;

    @Schema(description = "Horas aprovadas pela coordenação, sem limite")
    private Integer horasAprovadas;

    @Schema(description = "Horas aprovadas que contam para o curso, no máximo as exigidas")
    private Integer horasConsideradas;

    @Schema(description = "Horas registradas que ainda aguardam análise")
    private Integer horasPendentes;

    @Schema(description = "Horas que ainda faltam para completar o curso")
    private Integer horasFaltantes;

    @Schema(description = "Percentual concluído, de 0 a 100")
    private Integer percentual;

    @Schema(description = "Horas por categoria, com todas as categorias presentes")
    private List<ConsultarMeuProgressoDeAtividadesComplementaresCategoriaRetornoV1> porCategoria;
}
