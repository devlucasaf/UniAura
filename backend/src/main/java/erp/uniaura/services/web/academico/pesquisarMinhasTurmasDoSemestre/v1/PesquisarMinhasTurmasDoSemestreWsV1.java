package erp.uniaura.services.web.academico.pesquisarMinhasTurmasDoSemestre.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class PesquisarMinhasTurmasDoSemestreWsV1 extends BaseWs {

    private final PesquisarMinhasTurmasDoSemestreServiceV1 pesquisarMinhasTurmasDoSemestreServiceV1;

    // --- ENDPOINT DO ALUNO QUE LISTA AS PRÓPRIAS DISCIPLINAS, COM A SITUAÇÃO DA AVALIAÇÃO ---
    @GetMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Pesquisa as disciplinas das turmas do aluno logado",
            description = "Considera as turmas em que o aluno tem matrícula ativa. Cada item traz o uid usado para avaliarEntregaAtividade o docente e se a avaliação já foi feita. "
                    + "Lista vazia se o aluno ainda não está matriculado em nenhuma turma. Erro 422 se o usuário não tiver cadastro de aluno.")
    public PesquisarMinhasTurmasDoSemestreRetornoV1 pesquisar(@LoggedInUserId String usuarioUid) {
        return pesquisarMinhasTurmasDoSemestreServiceV1.pesquisarTurmasSemestre(Long.valueOf(usuarioUid));
    }
}
