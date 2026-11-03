package erp.uniaura.services.web.ouvidoria.registrarManifestacaoPublica.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarManifestacaoPublicaRetornoV1 {

    @Schema(description = "Número de protocolo para acompanhar a manifestação")
    private String protocolo;
}
