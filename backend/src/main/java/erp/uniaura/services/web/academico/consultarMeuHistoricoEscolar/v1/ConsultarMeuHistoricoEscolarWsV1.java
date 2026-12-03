package erp.uniaura.services.web.academico.consultarMeuHistoricoEscolar.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class ConsultarMeuHistoricoEscolarWsV1 extends BaseWs {

    private final ConsultarMeuHistoricoEscolarServiceV1 consultarMeuHistoricoEscolarServiceV1;

    // --- ENDPOINT DO ALUNO QUE CONSULTA O PRÓPRIO HISTÓRICO ---
    @GetMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Consulta o histórico escolar do aluno logado",
            description = "Devolve, por disciplina, as notas lançadas, a média ponderada pelo peso e a frequência, além da média geral. "
                    + "Inclui as disciplinas das turmas atuais mesmo sem nota. Erro 422 se o usuário não tiver cadastro de aluno.")
    public ConsultarMeuHistoricoEscolarRetornoV1 consultar(@LoggedInUserId String usuarioUid) {
        return consultarMeuHistoricoEscolarServiceV1.consultarHistoricoEscolar(Long.valueOf(usuarioUid));
    }
}
