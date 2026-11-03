package erp.uniaura.services.web.academico.pesquisarMinhasTurmasDoSemestre.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PesquisarMinhasTurmasDoSemestreRetornoV1 {

    @Schema(description = "Disciplinas das turmas em que o aluno tem matrícula ativa")
    private List<PesquisarMinhasTurmasDoSemestreDisciplinaRetornoV1> lista;
}
