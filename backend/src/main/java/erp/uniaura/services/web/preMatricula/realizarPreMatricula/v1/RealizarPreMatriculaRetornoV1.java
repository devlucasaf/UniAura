package erp.uniaura.services.web.preMatricula.realizarPreMatricula.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RealizarPreMatriculaRetornoV1 {

    @Schema(description = "Mensagem neutra: é a mesma exista ou não um cadastro com o e-mail ou o CPF informados")
    private String mensagem;

    @Schema(description = "Horas de validade do link de confirmação enviado ao e-mail pessoal")
    private Integer validadeHoras;
}
