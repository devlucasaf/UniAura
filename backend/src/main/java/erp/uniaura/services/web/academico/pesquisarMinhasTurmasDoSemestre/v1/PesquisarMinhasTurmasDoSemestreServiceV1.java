package erp.uniaura.services.web.academico.pesquisarMinhasTurmasDoSemestre.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;
import erp.uniaura.services.common.turma.ListarTurmasDoAlunoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PesquisarMinhasTurmasDoSemestreServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;
    private final ListarTurmasDoAlunoComponent listarTurmasDoAlunoComponent;

    // --- LISTA AS DISCIPLINAS DO ALUNO LOGADO E MARCA AS QUE ELE JÁ AVALIOU ---
    @Transactional(readOnly = true)
    public PesquisarMinhasTurmasDoSemestreRetornoV1 pesquisarTurmasSemestre(Long usuarioUid) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);

        List<Long> avaliadas = em()
                .createQuery("select a.turmaDisciplina.id from AvaliacaoDocente a where a.aluno = :aluno", Long.class)
                .setParameter("aluno", aluno)
                .getResultList();

        Set<Long> idsAvaliados = new HashSet<>(avaliadas);
        List<PesquisarMinhasTurmasDoSemestreDisciplinaRetornoV1> lista = new ArrayList<>();

        for (TurmaDisciplina turmaDisciplina : listarTurmasDoAlunoComponent.listar(aluno)) {
            PesquisarMinhasTurmasDoSemestreDisciplinaRetornoV1 item = new PesquisarMinhasTurmasDoSemestreDisciplinaRetornoV1();

            item.setTurmaDisciplinaUid(turmaDisciplina.getUid());
            item.setDisciplinaCodigo(turmaDisciplina.getDisciplina().getCodigo());
            item.setDisciplinaNome(turmaDisciplina.getDisciplina().getNome());
            item.setProfessorNome(turmaDisciplina.getProfessor().getUsuario().getNome());
            item.setTurmaCodigo(turmaDisciplina.getTurma().getCodigo());
            item.setJaAvaliada(idsAvaliados.contains(turmaDisciplina.getId()));
            lista.add(item);
        }

        PesquisarMinhasTurmasDoSemestreRetornoV1 retorno = new PesquisarMinhasTurmasDoSemestreRetornoV1();

        retorno.setLista(lista);

        return retorno;
    }
}
