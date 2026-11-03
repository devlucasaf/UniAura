package erp.uniaura.services.common.turma;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.StatusMatricula;
import erp.uniaura.persistence.entities.TurmaDisciplina;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ListarTurmasDoAlunoComponent extends BaseComponent {

    // --- AS DISCIPLINAS DAS TURMAS EM QUE O ALUNO TEM MATRÍCULA ATIVA, NA ORDEM DA SEMANA ---
    public List<TurmaDisciplina> listar(Aluno aluno) {
        List<TurmaDisciplina> encontradas = em()
                .createQuery("select td from TurmaDisciplina td"
                        + " join fetch td.disciplina"
                        + " join fetch td.turma"
                        + " join fetch td.professor p"
                        + " join fetch p.usuario"
                        + " where td.turma in (select m.turma from Matricula m where m.aluno = :aluno and m.status = :status)",
                        TurmaDisciplina.class)
                .setParameter("aluno", aluno)
                .setParameter("status", StatusMatricula.ATIVA)
                .getResultList();

        // --- O DIA É GRAVADO COMO TEXTO, ENTÃO A ORDEM DA SEMANA É DADA PELO ENUM, NÃO PELO BANCO ---
        return encontradas.stream()
                .sorted(Comparator.comparing((TurmaDisciplina td) -> td.getDiaSemana().ordinal())
                        .thenComparing(TurmaDisciplina::getHorarioInicio))
                .toList();
    }
}
