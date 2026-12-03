package erp.uniaura.services.web.atividadeComplementar.analisarAtividadeComplementar.v1;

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
public class AnalisarAtividadeComplementarWsV1 extends BaseWs {

    private final AnalisarAtividadeComplementarServiceV1 analisarAtividadeComplementarServiceV1;

    // --- ENDPOINT DA COORDENAÇÃO QUE APROVA OU RECUSA UMA ATIVIDADE COMPLEMENTAR ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_COORDENADOR'"})
    @Operation(summary = "Aprova ou recusa uma atividade complementar pendente",
            description = "Define a decisão (APROVADA ou RECUSADA) e, na recusa, o motivo. "
                    + "Erro 422 se a atividade não existir, já tiver sido analisada ou se faltar o motivo da recusa.")
    public void analisar(@LoggedInUserId String usuarioUid, @Valid @RequestBody AnalisarAtividadeComplementarParamsV1 params) {
        analisarAtividadeComplementarServiceV1.analisar(Long.valueOf(usuarioUid), params);
    }
}
