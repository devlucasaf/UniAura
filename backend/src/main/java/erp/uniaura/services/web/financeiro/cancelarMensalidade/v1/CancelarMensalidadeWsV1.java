package erp.uniaura.services.web.financeiro.cancelarMensalidade.v1;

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
public class CancelarMensalidadeWsV1 extends BaseWs {

    private final CancelarMensalidadeServiceV1 cancelarMensalidadeServiceV1;

    // --- ENDPOINT QUE CANCELA UMA MENSALIDADE EM ABERTO ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_FINANCEIRO'"})
    @Operation(summary = "Cancela uma mensalidade",
            description = "Marca como CANCELADA uma mensalidade pendente ou atrasada e registra na auditoria. Uma mensalidade cancelada não é reaberta nem paga. "
                    + "Erro 422 se a mensalidade não existir ou se já estiver paga ou cancelada.")
    public void cancelar(@LoggedInUserId String usuarioUid, @Valid @RequestBody CancelarMensalidadeParamsV1 params) {
        cancelarMensalidadeServiceV1.cancelar(Long.valueOf(usuarioUid), params);
    }
}
