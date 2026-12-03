package erp.uniaura.services.web.preMatricula.confirmarPreMatricula.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmarPreMatriculaParamsV1 {

    @Schema(description = "Token do link recebido no e-mail pessoal (43 caracteres)")
    @NotBlank(message = "O token é obrigatório.")
    @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "Link de confirmação inválido.")
    private String token;
}
