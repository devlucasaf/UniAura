package erp.uniaura.services.web.atividadeComplementar.registrarAtividadeComplementar.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.Uid;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class RegistrarAtividadeComplementarWsV1 extends BaseWs {

    private final RegistrarAtividadeComplementarServiceV1 registrarAtividadeComplementarServiceV1;

    // --- ENDPOINT DO ALUNO QUE REGISTRA UMA ATIVIDADE COMPLEMENTAR ---
    @PostMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Registra uma atividade complementar do aluno logado",
            description = "Cria a atividade com status PENDENTE e devolve o uid. As horas só contam no progresso depois que a coordenação aprovar. "
                    + "Erro 422 se o usuário não tiver cadastro de aluno.")
    public Uid registrar(@LoggedInUserId String usuarioUid, @Valid @RequestBody RegistrarAtividadeComplementarParamsV1 params) {
        return registrarAtividadeComplementarServiceV1.registrar(Long.valueOf(usuarioUid), params);
    }
}
