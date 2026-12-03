package erp.uniaura.services.common.comunicado;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Comunicado;
import erp.uniaura.persistence.entities.PublicoAlvoComunicado;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Turma;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.turma.VerificarAcessoATurmaComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificarAutorizacaoDoComunicadoComponent extends BaseComponent {

    private final VerificarAcessoATurmaComponent verificarAcessoATurmaComponent;

    // --- SÓ O AUTOR, A COORDENAÇÃO OU O ADMIN PODEM ALTERAR OU REMOVER O COMUNICADO ---
    public void validarPodeEditar(Comunicado comunicado, Usuario autenticado) {
        boolean equipeDeDirecao = autenticado.getRole() == TipoUsuario.ADMIN
                || autenticado.getRole() == TipoUsuario.COORDENADOR;

        if (equipeDeDirecao || comunicado.getAutor().getId().equals(autenticado.getId())) {
            return;
        }

        throw new BusinessException("Apenas o autor ou a coordenação podem alterarDadosAcademicosUsuario este comunicado.");
    }

    // --- O PROFESSOR SÓ PUBLICA PARA UMA TURMA EM QUE LECIONA ---
    public void validarPodePublicar(Usuario autenticado, PublicoAlvoComunicado publicoAlvo, Turma turma) {
        if (autenticado.getRole() != TipoUsuario.PROFESSOR) {
            return;
        }

        if (publicoAlvo != PublicoAlvoComunicado.TURMA || turma == null) {
            throw new BusinessException("O professor só pode publicar comunicados para uma turma em que leciona.");
        }

        verificarAcessoATurmaComponent.validarTurma(autenticado, turma);
    }
}
