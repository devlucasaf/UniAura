package erp.uniaura.services.web.ouvidoria.consultarManifestacaoPorProtocolo.v1;

import erp.uniaura.persistence.entities.StatusManifestacao;
import erp.uniaura.persistence.entities.TipoManifestacao;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ConsultarManifestacaoPorProtocoloRetornoV1 {

    private String protocolo;
    private TipoManifestacao tipo;
    private StatusManifestacao status;
    private String assunto;

    @Schema(description = "Texto enviado por quem registrou")
    private String descricao;
    private LocalDateTime criadoEm;
    private LocalDate prazoResposta;
    private LocalDateTime respondidoEm;
    private String respostaFinal;

    @Schema(description = "Respostas da ouvidoria visíveis a quem registrou, da mais antiga para a mais recente")
    private List<ConsultarManifestacaoPorProtocoloRespostaRetornoV1> respostas;
}
