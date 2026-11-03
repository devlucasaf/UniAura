package erp.uniaura.services.web.atividadeComplementar.pesquisarAtividadesComplementares.v1;

import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PesquisarAtividadesComplementaresAtividadeRetornoV1 {

    @Schema(description = "Identificador público da atividade")
    private Long                            uid;
    private Long                            alunoUid;
    private String                          alunoNome;
    private String                          alunoMatriculaRA;
    private String                          descricao;
    private CategoriaAtividadeComplementar  categoria;
    private Integer                         horas;
    private StatusAtividadeComplementar     status;
    private String                          motivoRecusa;
    private LocalDateTime                   criadoEm;
}
