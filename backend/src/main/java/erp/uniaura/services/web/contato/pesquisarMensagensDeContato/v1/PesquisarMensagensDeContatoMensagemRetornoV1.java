package erp.uniaura.services.web.contato.pesquisarMensagensDeContato.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PesquisarMensagensDeContatoMensagemRetornoV1 {

    @Schema(description = "Identificador público da mensagem")
    private Long uid;
    private String nome;
    private String email;
    private String telefone;
    private String assunto;

    @Schema(description = "Primeiros 120 caracteres da mensagem; o texto completo vem no detalhe")
    private String resumo;
    private LocalDateTime criadoEm;

    @Schema(description = "Quando foi marcada como respondida; nulo se ainda está pendente")
    private LocalDateTime respondidaEm;
}
