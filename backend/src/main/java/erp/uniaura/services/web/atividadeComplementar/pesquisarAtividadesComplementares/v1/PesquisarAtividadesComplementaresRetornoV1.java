package erp.uniaura.services.web.atividadeComplementar.pesquisarAtividadesComplementares.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PesquisarAtividadesComplementaresRetornoV1 {

    @Schema(description = "Total de atividades que atendem ao filtro, ignorando a paginação")
    private Long total;

    @Schema(description = "Atividades da página pedida")
    private List<PesquisarAtividadesComplementaresAtividadeRetornoV1> lista;
}
