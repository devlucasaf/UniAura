package erp.uniaura.services.web.academico.consultarMeuHistoricoEscolar.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ConsultarMeuHistoricoEscolarDisciplinaRetornoV1 {

    private String                                          disciplinaCodigo;
    private String                                          disciplinaNome;
    private Integer                                         cargaHoraria;
    private String                                          turmaCodigo;
    private String                                          professorNome;

    @Schema(description = "Média ponderada pelo peso de cada nota; nula se ainda não há nota")
    private BigDecimal                                      media;

    @Schema(description = "Aulas com frequência lançada")
    private Long                                            totalAulas;
    private Long                                            faltas;

    @Schema(description = "Percentual de presença sobre as aulas com frequência lançada")
    private BigDecimal                                      percentualPresenca;
    private List<ConsultarMeuHistoricoEscolarNotaRetornoV1> notas;
}
