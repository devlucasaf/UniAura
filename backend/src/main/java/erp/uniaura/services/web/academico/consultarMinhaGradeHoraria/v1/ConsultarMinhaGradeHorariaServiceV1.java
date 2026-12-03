package erp.uniaura.services.web.academico.consultarMinhaGradeHoraria.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;
import erp.uniaura.services.common.turma.ListarTurmasDoAlunoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultarMinhaGradeHorariaServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;
    private final ListarTurmasDoAlunoComponent listarTurmasDoAlunoComponent;

    // --- MONTA A GRADE SEMANAL DO ALUNO LOGADO A PARTIR DAS TURMAS EM QUE ELE ESTÁ MATRICULADO ---
    @Transactional(readOnly = true)
    public ConsultarMinhaGradeHorariaRetornoV1 consultarGradeHoraria(Long usuarioUid) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);

        List<ConsultarMinhaGradeHorariaAulaRetornoV1> aulas = new ArrayList<>();

        for (TurmaDisciplina turmaDisciplina : listarTurmasDoAlunoComponent.listar(aluno)) {
            ConsultarMinhaGradeHorariaAulaRetornoV1 aula = new ConsultarMinhaGradeHorariaAulaRetornoV1();

            aula.setDiaSemana(turmaDisciplina.getDiaSemana());
            aula.setHorarioInicio(turmaDisciplina.getHorarioInicio());
            aula.setHorarioFim(turmaDisciplina.getHorarioFim());
            aula.setDisciplinaNome(turmaDisciplina.getDisciplina().getNome());
            aula.setProfessorNome(turmaDisciplina.getProfessor().getUsuario().getNome());
            aula.setTurmaCodigo(turmaDisciplina.getTurma().getCodigo());
            aula.setSala(turmaDisciplina.getTurma().getSala());
            aulas.add(aula);
        }

        ConsultarMinhaGradeHorariaRetornoV1 ConsultarGradeHorariaRetorno = new ConsultarMinhaGradeHorariaRetornoV1();

        ConsultarGradeHorariaRetorno.setAulas(aulas);

        return ConsultarGradeHorariaRetorno;
    }
}
