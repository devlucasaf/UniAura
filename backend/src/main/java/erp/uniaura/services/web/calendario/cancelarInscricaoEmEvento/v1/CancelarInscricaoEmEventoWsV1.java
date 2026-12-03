package erp.uniaura.services.web.calendario.cancelarInscricaoEmEvento.v1;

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
public class CancelarInscricaoEmEventoWsV1 extends BaseWs {

    private final CancelarInscricaoEmEventoServiceV1 cancelarInscricaoEmEventoServiceV1;

    // --- ENDPOINT QUE CANCELA A INSCRIÇÃO DO USUÁRIO LOGADO EM UM EVENTO ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_COORDENADOR'", "'ROLE_SECRETARIA'", "'ROLE_PROFESSOR'", "'ROLE_ALUNO'", "'ROLE_RESPONSAVEL'"})
    @Operation(summary = "Cancela a inscrição do usuário logado em um evento",
            description = "Erro 422 se o evento não existir ou se o usuário não estiver inscrito nele.")
    public void cancelar(@LoggedInUserId String usuarioUid, @Valid @RequestBody CancelarInscricaoEmEventoParamsV1 params) {
        cancelarInscricaoEmEventoServiceV1.cancelar(Long.valueOf(usuarioUid), params);
    }
}
