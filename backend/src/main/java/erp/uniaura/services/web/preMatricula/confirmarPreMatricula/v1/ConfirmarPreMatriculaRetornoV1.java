package erp.uniaura.services.web.preMatricula.confirmarPreMatricula.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmarPreMatriculaRetornoV1 {

    private String nome;

    @Schema(description = "E-mail institucional, usado para entrar no sistema")
    private String email;

    @Schema(description = "Número de matrícula (RA), mostrado só depois da confirmação")
    private String matriculaRA;
    private String curso;
}
