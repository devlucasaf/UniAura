package erp.uniaura.services.web.notificacao.marcarNotificacaoComoLida.v1;

import cloudsupport.security.IsAuthenticated;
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
public class MarcarNotificacaoComoLidaWsV1 extends BaseWs {

    private final MarcarNotificacaoComoLidaServiceV1 marcarNotificacaoComoLidaServiceV1;

    // --- ENDPOINT DE QUALQUER USUÁRIO LOGADO QUE MARCA UMA DAS PRÓPRIAS NOTIFICAÇÕES COMO LIDA ---
    @PostMapping
    @IsAuthenticated
    @Operation(summary = "Marca uma notificação do usuário logado como lida",
            description = "Erro 422 se a notificação não existir ou não for do usuário.")
    public void marcar(@LoggedInUserId String usuarioUid, @Valid @RequestBody MarcarNotificacaoComoLidaParamsV1 params) {
        marcarNotificacaoComoLidaServiceV1.marcar(Long.valueOf(usuarioUid), params);
    }
}
