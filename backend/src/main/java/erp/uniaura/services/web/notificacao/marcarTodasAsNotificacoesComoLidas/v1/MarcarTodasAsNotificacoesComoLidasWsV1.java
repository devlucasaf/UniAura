package erp.uniaura.services.web.notificacao.marcarTodasAsNotificacoesComoLidas.v1;

import cloudsupport.security.IsAuthenticated;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;

@Ws
@RequiredArgsConstructor
public class MarcarTodasAsNotificacoesComoLidasWsV1 extends BaseWs {

    private final MarcarTodasAsNotificacoesComoLidasServiceV1 marcarTodasAsNotificacoesComoLidasServiceV1;

    // --- ENDPOINT DE QUALQUER USUÁRIO LOGADO QUE MARCA TODAS AS PRÓPRIAS NOTIFICAÇÕES COMO LIDAS ---
    @PostMapping
    @IsAuthenticated
    @Operation(summary = "Marca todas as notificações do usuário logado como lidas",
            description = "Não tem parâmetros; vale para as notificações do usuário identificado pelo token.")
    public void marcar(@LoggedInUserId String usuarioUid) {
        marcarTodasAsNotificacoesComoLidasServiceV1.marcar(Long.valueOf(usuarioUid));
    }
}
