package erp.uniaura.services.web.calendario.inscreverEmEvento.v1;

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
public class InscreverEmEventoWsV1 extends BaseWs {

    private final InscreverEmEventoServiceV1 inscreverEmEventoServiceV1;

    // --- ENDPOINT QUE INSCREVE O USUÁRIO LOGADO EM UM EVENTO ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_COORDENADOR'", "'ROLE_SECRETARIA'", "'ROLE_PROFESSOR'", "'ROLE_ALUNO'", "'ROLE_RESPONSAVEL'"})
    @Operation(summary = "Inscreve o usuário logado em um evento do calendário",
            description = "Erro 422 se o evento não existir, não for do tipo EVENTO, já tiver acontecido, se o usuário já estiver inscrito ou se as vagas tiverem acabado.")
    public void inscrever(@LoggedInUserId String usuarioUid, @Valid @RequestBody InscreverEmEventoParamsV1 params) {
        inscreverEmEventoServiceV1.inscrever(Long.valueOf(usuarioUid), params);
    }
}
