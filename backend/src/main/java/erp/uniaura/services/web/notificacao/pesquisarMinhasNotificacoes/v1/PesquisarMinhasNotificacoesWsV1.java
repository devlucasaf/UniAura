package erp.uniaura.services.web.notificacao.pesquisarMinhasNotificacoes.v1;

import cloudsupport.security.IsAuthenticated;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class PesquisarMinhasNotificacoesWsV1 extends BaseWs {

    private final PesquisarMinhasNotificacoesServiceV1 pesquisarMinhasNotificacoesServiceV1;

    // --- ENDPOINT DE QUALQUER USUÁRIO LOGADO QUE LISTA AS PRÓPRIAS NOTIFICAÇÕES ---
    @GetMapping
    @IsAuthenticated
    @Operation(summary = "Pesquisa as notificações do usuário logado de forma paginada",
            description = "Devolve só as notificações do usuário identificado pelo token, da mais recente para a mais antiga, com a contagem de não lidas.")
    public PesquisarMinhasNotificacoesRetornoV1 pesquisar(@LoggedInUserId String usuarioUid, @Valid @ParameterObject PesquisarMinhasNotificacoesParamsV1 params) {
        return pesquisarMinhasNotificacoesServiceV1.pesquisar(Long.valueOf(usuarioUid), params);
    }
}
