package erp.uniaura.services.web.contato.detalharMensagemDeContato.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DetalharMensagemDeContatoRetornoV1 {

    private Long uid;
    private String nome;
    private String email;
    private String telefone;
    private String assunto;

    @Schema(description = "Texto completo da mensagem")
    private String mensagem;
    private LocalDateTime criadoEm;
    private LocalDateTime respondidaEm;

    @Schema(description = "Nome de quem marcou a mensagem como respondida")
    private String respondidaPorNome;
}
