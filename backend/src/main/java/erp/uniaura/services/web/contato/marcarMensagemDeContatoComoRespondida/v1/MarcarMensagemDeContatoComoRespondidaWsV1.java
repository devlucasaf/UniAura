package erp.uniaura.services.web.contato.marcarMensagemDeContatoComoRespondida.v1;

import cloudsupport.security.HasAnyAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class MarcarMensagemDeContatoComoRespondidaWsV1 extends BaseWs {

    private final MarcarMensagemDeContatoComoRespondidaServiceV1 marcarMensagemDeContatoComoRespondidaServiceV1;

    // --- ENDPOINT DA EQUIPE QUE MARCA UMA MENSAGEM DO FALE CONOSCO COMO RESPONDIDA ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_SECRETARIA'"})
    @Operation(summary = "Marca uma mensagem do Fale conosco como respondida",
            description = "Grava quem respondeu e quando. A resposta em si é enviada fora do sistema, pelo e-mail da mensagem. Erro 422 se a mensagem não existir ou já estiver respondida.")
    public void marcar(@LoggedInUserId String usuarioUid, @Valid @RequestBody MarcarMensagemDeContatoComoRespondidaParamsV1 params) {
        marcarMensagemDeContatoComoRespondidaServiceV1.marcar(Long.valueOf(usuarioUid), params);
    }
}
