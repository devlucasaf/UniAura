package erp.uniaura.services.web.contato.pesquisarMensagensDeContato.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PesquisarMensagensDeContatoRetornoV1 {

    @Schema(description = "Total de mensagens que atendem ao filtro, ignorando a paginação")
    private Long total;

    @Schema(description = "Mensagens da página pedida")
    private List<PesquisarMensagensDeContatoMensagemRetornoV1> lista;
}
