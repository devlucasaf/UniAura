package erp.uniaura.services.web.calendario.pesquisarMinhasInscricoes.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PesquisarMinhasInscricoesRetornoV1 {

    @Schema(description = "Eventos em que o usuário está inscrito, do mais próximo para o mais distante")
    private List<PesquisarMinhasInscricoesInscricaoRetornoV1> lista;
}
