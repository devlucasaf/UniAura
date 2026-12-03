package erp.uniaura.services.web.calendario.pesquisarMinhasInscricoes.v1;

import cloudsupport.security.HasAnyAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class PesquisarMinhasInscricoesWsV1 extends BaseWs {

    private final PesquisarMinhasInscricoesServiceV1 pesquisarMinhasInscricoesServiceV1;

    // --- ENDPOINT QUE LISTA OS EVENTOS EM QUE O USUÁRIO LOGADO ESTÁ INSCRITO ---
    @GetMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_COORDENADOR'", "'ROLE_SECRETARIA'", "'ROLE_PROFESSOR'", "'ROLE_ALUNO'", "'ROLE_RESPONSAVEL'"})
    @Operation(summary = "Pesquisa as inscrições em eventos do usuário logado",
            description = "Devolve os eventos em que o usuário identificado pelo token está inscrito, ordenados pela data de início.")
    public PesquisarMinhasInscricoesRetornoV1 pesquisar(@LoggedInUserId String usuarioUid) {
        return pesquisarMinhasInscricoesServiceV1.pesquisar(Long.valueOf(usuarioUid));
    }
}
