package erp.uniaura.services.web.notificacao.pesquisarMinhasNotificacoes.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PesquisarMinhasNotificacoesRetornoV1 {

    @Schema(description = "Total de notificações que atendem ao filtro, ignorando a paginação")
    private Long total;

    @Schema(description = "Quantidade de notificações não lidas do usuário, com ou sem filtro")
    private Long naoLidas;

    @Schema(description = "Notificações da página pedida, da mais recente para a mais antiga")
    private List<PesquisarMinhasNotificacoesNotificacaoRetornoV1> lista;
}
