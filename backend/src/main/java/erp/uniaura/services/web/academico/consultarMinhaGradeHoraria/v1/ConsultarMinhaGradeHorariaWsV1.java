package erp.uniaura.services.web.academico.consultarMinhaGradeHoraria.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class ConsultarMinhaGradeHorariaWsV1 extends BaseWs {

    private final ConsultarMinhaGradeHorariaServiceV1 consultarMinhaGradeHorariaServiceV1;

    // --- ENDPOINT DO ALUNO QUE CONSULTA A PRÓPRIA GRADE HORÁRIA SEMANAL ---
    @GetMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Consulta a grade horária semanal do aluno logado",
            description = "Devolve as aulas das turmas em que o aluno tem matrícula ativa, com dia, horário, disciplina, professor e sala. "
                    + "Lista vazia se o aluno ainda não está matriculado em nenhuma turma. Erro 422 se o usuário não tiver cadastro de aluno.")
    public ConsultarMinhaGradeHorariaRetornoV1 consultar(@LoggedInUserId String usuarioUid) {
        return consultarMinhaGradeHorariaServiceV1.consultarGradeHoraria(Long.valueOf(usuarioUid));
    }
}
