package erp.uniaura.services.web.notificacao.pesquisarMinhasNotificacoes.v1;

import erp.uniaura.persistence.entities.TipoNotificacao;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PesquisarMinhasNotificacoesNotificacaoRetornoV1 {

    @Schema(description = "Identificador público da notificação")
    private Long uid;
    private TipoNotificacao tipo;
    private String titulo;
    private String texto;

    @Schema(description = "Rota interna para onde a notificação leva; nula se não leva a lugar nenhum")
    private String link;
    private Boolean lida;
    private LocalDateTime criadoEm;
}
