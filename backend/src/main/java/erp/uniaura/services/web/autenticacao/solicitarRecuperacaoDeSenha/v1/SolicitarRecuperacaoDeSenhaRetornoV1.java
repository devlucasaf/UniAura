package erp.uniaura.services.web.autenticacao.solicitarRecuperacaoDeSenha.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolicitarRecuperacaoDeSenhaRetornoV1 {

    @Schema(description = "Mensagem neutra: é a mesma exista ou não o cadastro e conferam ou não os dados")
    private String mensagem;

    @Schema(description = "Minutos de validade do código enviado por e-mail")
    private Integer validadeMinutos;
}
