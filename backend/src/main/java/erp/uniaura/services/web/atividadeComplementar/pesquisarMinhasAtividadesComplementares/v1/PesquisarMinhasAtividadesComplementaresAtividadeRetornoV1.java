package erp.uniaura.services.web.atividadeComplementar.pesquisarMinhasAtividadesComplementares.v1;

import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1 {

    @Schema(description = "Identificador público da atividade")
    private Long                            uid;
    private String                          descricao;
    private CategoriaAtividadeComplementar  categoria;
    private Integer                         horas;
    private StatusAtividadeComplementar     status;

    @Schema(description = "Motivo informado pela coordenação quando a atividade foi recusada")
    private String                          motivoRecusa;
    private LocalDateTime                   criadoEm;
}
