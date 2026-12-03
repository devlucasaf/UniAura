package erp.uniaura.services.common.aluno;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.responsavel.BuscarResponsavelComponent;
import erp.uniaura.services.common.responsavel.BuscarVinculoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificarAcessoAoAlunoComponent extends BaseComponent {

    private static final String MENSAGEM_NEGADA = "Aluno não encontrado.";

    private final BuscarResponsavelComponent buscarResponsavelComponent;
    private final BuscarVinculoComponent buscarVinculoComponent;

    // --- VALIDA SE O USUÁRIO AUTENTICADO PODE ACESSAR O ALUNO, LANÇANDO EXCEÇÃO SE NEGADO ---
    public void validar(Usuario autenticado, Aluno aluno) {
        if (permitido(autenticado, aluno)) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- VERIFICA SE O PERFIL DO USUÁRIO TEM PERMISSÃO SOBRE O ALUNO ---
    private boolean permitido(Usuario autenticado, Aluno aluno) {
        TipoUsuario perfil = autenticado.getRole();

        if (perfil == TipoUsuario.ADMIN || perfil == TipoUsuario.COORDENADOR || perfil == TipoUsuario.SECRETARIA) {
            return true;
        }

        if (perfil == TipoUsuario.ALUNO) {
            return aluno.getUsuario().getUid().equals(autenticado.getUid());
        }

        if (perfil == TipoUsuario.RESPONSAVEL) {
            return buscarVinculoComponent
                    .buscar(buscarResponsavelComponent.buscarPorUsuarioUid(autenticado.getUid()), aluno)
                    .isPresent();
        }

        if (perfil == TipoUsuario.PROFESSOR) {
            return professorLecionaParaOAluno(autenticado, aluno);
        }

        return false;
    }

    // --- O PROFESSOR LECIONA ALGUMA DISCIPLINA NUMA TURMA EM QUE O ALUNO ESTÁ MATRICULADO ---
    private boolean professorLecionaParaOAluno(Usuario professor, Aluno aluno) {
        Long quantidade = em()
                .createQuery("select count(td) from TurmaDisciplina td, Matricula m "
                        + "where m.turma = td.turma and m.aluno = :aluno and m.status in (:status) and td.professor.usuario = :professor",
                        Long.class)
                .setParameter("aluno", aluno)
                .setParameter("status", VinculosDeTurma.STATUS_COM_VINCULO)
                .setParameter("professor", professor)
                .getSingleResult();

        return quantidade > 0;
    }
}
