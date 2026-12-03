package erp.uniaura.services.web.atividadeComplementar.removerAtividadeComplementar.v1;

import cloudsupport.security.HasAuthority;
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
public class RemoverAtividadeComplementarWsV1 extends BaseWs {

    private final RemoverAtividadeComplementarServiceV1 removerAtividadeComplementarServiceV1;

    // --- ENDPOINT DO ALUNO QUE REMOVE UMA ATIVIDADE COMPLEMENTAR PENDENTE ---
    @PostMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Remove uma atividade complementar pendente do aluno logado",
            description = "Remove a atividade identificada pelo uid. Erro 422 se a atividade não for do aluno, não existir ou já tiver sido aprovada ou recusada.")
    public void remover(@LoggedInUserId String usuarioUid, @Valid @RequestBody RemoverAtividadeComplementarParamsV1 params) {
        removerAtividadeComplementarServiceV1.remover(Long.valueOf(usuarioUid), params);
    }
}
