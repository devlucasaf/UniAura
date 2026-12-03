package erp.uniaura.services.common.tcc;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Tcc;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

@Component
public class VerificarAcessoAoTccComponent extends BaseComponent {

    static final String MENSAGEM = "TCC não encontrado.";

    // --- VALIDA O ACESSO AO TCC, NEGANDO A SECRETARIA ---
    public void validar(Tcc tcc, Usuario autenticado) {
        if (autenticado.getRole() == TipoUsuario.SECRETARIA) {
            throw new BusinessException(MENSAGEM);
        }
        validarDetalhe(tcc, autenticado);
    }

    // --- O MESMO, MAIS A SECRETARIA, QUE CONSULTA O CADASTRO DO TCC ---
    public void validarDetalhe(Tcc tcc, Usuario autenticado) {
        TipoUsuario perfil = autenticado.getRole();

        if (perfil == TipoUsuario.ADMIN || perfil == TipoUsuario.COORDENADOR || perfil == TipoUsuario.SECRETARIA) {
            return;
        }

        if (perfil == TipoUsuario.PROFESSOR && professorTemVinculo(tcc, autenticado)) {
            return;
        }

        if (perfil == TipoUsuario.ALUNO && tcc.getAluno().getUsuario().getUid().equals(autenticado.getUid())) {
            return;
        }
        throw new BusinessException(MENSAGEM);
    }

    // --- PROFESSOR ORIENTADOR, COORIENTADOR OU MEMBRO DA BANCA TEM VÍNCULO COM O TCC ---
    private boolean professorTemVinculo(Tcc tcc, Usuario professor) {
        if (tcc.getProfessorOrientador().getUsuario().getUid().equals(professor.getUid())) {
            return true;
        }

        if (tcc.getProfessorCoorientador() != null && tcc.getProfessorCoorientador().getUsuario().getUid().equals(professor.getUid())) {
            return true;
        }

        Long naBanca = em()
                .createQuery("select count(m) from BancaTccMembro m where m.tcc = :tcc and m.professor.usuario = :usuario", Long.class)
                .setParameter("tcc", tcc)
                .setParameter("usuario", professor)
                .getSingleResult();

        return naBanca > 0;
    }
}
