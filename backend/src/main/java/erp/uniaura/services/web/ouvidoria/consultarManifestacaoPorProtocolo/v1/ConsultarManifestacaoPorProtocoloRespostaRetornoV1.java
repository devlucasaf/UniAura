package erp.uniaura.services.web.ouvidoria.consultarManifestacaoPorProtocolo.v1;

import erp.uniaura.persistence.entities.StatusManifestacao;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ConsultarManifestacaoPorProtocoloRespostaRetornoV1 {

    private String mensagem;
    private StatusManifestacao statusNovo;
    private LocalDateTime criadoEm;
}
