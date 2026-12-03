package erp.uniaura.services.common.turma;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Disciplina;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Turma;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.aluno.VinculosDeTurma;

import org.springframework.stereotype.Component;

@Component
public class VerificarAcessoATurmaComponent extends BaseComponent {

    private static final String MENSAGEM_NEGADA = "Turma não encontrada.";

    // --- ACESSO À TURMA INTEIRA: O PROFESSOR PRECISA LECIONAR ALGUMA DISCIPLINA NELA ---
    public void validarTurma(Usuario autenticado, Turma turma) {
        if (equipe(autenticado) || alunoOuResponsavelDaTurma(autenticado, turma) || professorDaTurma(autenticado, turma)) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- ACESSO A UMA DISCIPLINA DA TURMA: O PROFESSOR PRECISA SER O RESPONSÁVEL POR ELA ---
    public void validarDisciplinaDaTurma(Usuario autenticado, TurmaDisciplina turmaDisciplina) {
        if (equipe(autenticado) || alunoOuResponsavelDaTurma(autenticado, turmaDisciplina.getTurma())
                || professorDaDisciplina(autenticado, turmaDisciplina)) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- O MESMO ACESSO, QUANDO A REQUISIÇÃO TRAZ O UID DA TURMA E O DA DISCIPLINA EM VEZ DO VÍNCULO ---
    public void validarDisciplinaDaTurma(Usuario autenticado, Turma turma, Disciplina disciplina) {
        if (equipe(autenticado) || alunoOuResponsavelDaTurma(autenticado, turma)) {
            return;
        }

        if (autenticado.getRole() == TipoUsuario.PROFESSOR && professorLecionaADisciplina(autenticado, turma, disciplina)) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- ADMIN, COORDENADOR E SECRETARIA TÊM ACESSO IRRESTRITO ---
    private boolean equipe(Usuario autenticado) {
        TipoUsuario perfil = autenticado.getRole();

        return perfil == TipoUsuario.ADMIN || perfil == TipoUsuario.COORDENADOR || perfil == TipoUsuario.SECRETARIA;
    }

    // --- ALUNO MATRICULADO OU RESPONSÁVEL POR ALUNO MATRICULADO NA TURMA ---
    private boolean alunoOuResponsavelDaTurma(Usuario autenticado, Turma turma) {
        if (autenticado.getRole() == TipoUsuario.ALUNO) {
            Long matriculas = em()
                    .createQuery("select count(m) from Matricula m where m.turma = :turma and m.status in (:status) and m.aluno.usuario = :usuario", Long.class)
                    .setParameter("turma", turma)
                    .setParameter("status", VinculosDeTurma.STATUS_COM_VINCULO)
                    .setParameter("usuario", autenticado)
                    .getSingleResult();

            return matriculas > 0;
        }

        if (autenticado.getRole() == TipoUsuario.RESPONSAVEL) {
            Long vinculados = em()
                    .createQuery("select count(m) from Matricula m, ResponsavelAluno v "
                            + "where m.turma = :turma and m.status in (:status) and v.aluno = m.aluno and v.responsavel.usuario = :usuario", Long.class)
                    .setParameter("turma", turma)
                    .setParameter("status", VinculosDeTurma.STATUS_COM_VINCULO)
                    .setParameter("usuario", autenticado)
                    .getSingleResult();

            return vinculados > 0;
        }

        return false;
    }

    // --- PROFESSOR QUE LECIONA QUALQUER DISCIPLINA NA TURMA ---
    private boolean professorDaTurma(Usuario autenticado, Turma turma) {
        if (autenticado.getRole() != TipoUsuario.PROFESSOR) {
            return false;
        }

        Long quantidade = em()
                .createQuery("select count(td) from TurmaDisciplina td where td.turma = :turma and td.professor.usuario = :usuario", Long.class)
                .setParameter("turma", turma)
                .setParameter("usuario", autenticado)
                .getSingleResult();

        return quantidade > 0;
    }

    // --- PROFESSOR RESPONSÁVEL PELA DISCIPLINA ESPECÍFICA DA TURMA ---
    private boolean professorDaDisciplina(Usuario autenticado, TurmaDisciplina turmaDisciplina) {
        return autenticado.getRole() == TipoUsuario.PROFESSOR
                && turmaDisciplina.getProfessor().getUsuario().getUid().equals(autenticado.getUid());
    }

    // --- PROFESSOR QUE LECIONA A DISCIPLINA INFORMADA NA TURMA INFORMADA ---
    private boolean professorLecionaADisciplina(Usuario autenticado, Turma turma, Disciplina disciplina) {
        Long quantidade = em()
                .createQuery("select count(td) from TurmaDisciplina td where td.turma = :turma and td.disciplina = :disciplina and td.professor.usuario = :usuario", Long.class)
                .setParameter("turma", turma)
                .setParameter("disciplina", disciplina)
                .setParameter("usuario", autenticado)
                .getSingleResult();

        return quantidade > 0;
    }
}
