package erp.uniaura.services.web.contato.detalharMensagemDeContato.v1;

import cloudsupport.security.HasAnyAuthority;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class DetalharMensagemDeContatoWsV1 extends BaseWs {

    private final DetalharMensagemDeContatoServiceV1 detalharMensagemDeContatoServiceV1;

    // --- ENDPOINT DA EQUIPE QUE DETALHA UMA MENSAGEM DO FALE CONOSCO ---
    @GetMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_SECRETARIA'"})
    @Operation(summary = "Detalha uma mensagem do Fale conosco",
            description = "Devolve o texto completo e os dados de contato da mensagem identificada pelo uid. Erro 422 se a mensagem não existir.")
    public DetalharMensagemDeContatoRetornoV1 detalhar(@Valid @ParameterObject DetalharMensagemDeContatoParamsV1 params) {
        return detalharMensagemDeContatoServiceV1.detalhar(params);
    }
}
