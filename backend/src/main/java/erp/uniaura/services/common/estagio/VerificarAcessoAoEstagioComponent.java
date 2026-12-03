package erp.uniaura.services.common.estagio;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Estagio;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

@Component
public class VerificarAcessoAoEstagioComponent extends BaseComponent {

    static final String MENSAGEM = "Estágio não encontrado.";

    // --- ADMIN, COORDENAÇÃO E SECRETARIA; O PROFESSOR SÓ SE FOR O ORIENTADOR DO ESTÁGIO; O ALUNO SÓ O PRÓPRIO ---
    public void validar(Estagio estagio, Usuario autenticado) {
        TipoUsuario perfil = autenticado.getRole();

        if (perfil == TipoUsuario.ADMIN || perfil == TipoUsuario.COORDENADOR || perfil == TipoUsuario.SECRETARIA) {
            return;
        }

        if (perfil == TipoUsuario.PROFESSOR && estagio.getProfessorOrientador() != null
                && estagio.getProfessorOrientador().getUsuario().getUid().equals(autenticado.getUid())) {
            return;
        }

        if (perfil == TipoUsuario.ALUNO && estagio.getAluno().getUsuario().getUid().equals(autenticado.getUid())) {
            return;
        }

        throw new BusinessException(MENSAGEM);
    }
}
