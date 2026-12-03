package erp.uniaura.services.common.usuario;

import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.RevogarRefreshTokensDoUsuarioComponent;

import cloudsupport.services.BaseComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

// --- DESATIVA O USUÁRIO E ENCERRA TODAS AS SESSÕES DELE ---
// Remover o cadastro de funcionário, aluno, professor ou responsável apaga só a linha específica; o Usuario continuava ativo,
// com o mesmo perfil, e a pessoa seguia entrando no sistema. O usuário não é apagado porque auditoria e histórico apontam para ele.
@Component
@RequiredArgsConstructor
public class DesativarUsuarioComponent extends BaseComponent {

    private final RevogarRefreshTokensDoUsuarioComponent revogarRefreshTokensDoUsuarioComponent;

    public void desativar(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        usuario.setAtivo(false);
        usuario.merge();

        revogarRefreshTokensDoUsuarioComponent.revogarTodosRefreshTokensUsuario(usuario);
    }
}
