package erp.uniaura.services.web.ouvidoria.consultarManifestacaoPorProtocolo.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsultarManifestacaoPorProtocoloParamsV1 {

    @Schema(description = "Número de protocolo recebido ao registrarRefreshTokenRecemEmitido a manifestação")
    @NotBlank(message = "O protocolo é obrigatório.")
    @Size(max = 30, message = "O protocolo deve ter no máximo 30 caracteres.")
    private String protocolo;

    @Schema(description = "CPF de quem registrou, com ou sem pontuação")
    @NotBlank(message = "O CPF é obrigatório.")
    @Size(max = 14, message = "O CPF deve ter no máximo 14 caracteres.")
    private String cpf;
}
