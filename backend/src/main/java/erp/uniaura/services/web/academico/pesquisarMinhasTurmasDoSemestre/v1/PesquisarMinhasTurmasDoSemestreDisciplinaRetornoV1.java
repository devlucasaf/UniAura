package erp.uniaura.services.web.academico.pesquisarMinhasTurmasDoSemestre.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PesquisarMinhasTurmasDoSemestreDisciplinaRetornoV1 {

    @Schema(description = "Identificador público do vínculo entre turma e disciplina; é o valor pedido ao registrarRefreshTokenRecemEmitido a avaliação do docente")
    private Long        turmaDisciplinaUid;
    private String      disciplinaCodigo;
    private String      disciplinaNome;
    private String      professorNome;
    private String      turmaCodigo;

    @Schema(description = "Se o aluno já avaliou o professor desta disciplina")
    private Boolean     jaAvaliada;
}
