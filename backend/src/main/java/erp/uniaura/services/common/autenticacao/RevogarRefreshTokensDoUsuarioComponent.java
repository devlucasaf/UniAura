package erp.uniaura.services.common.autenticacao;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class RevogarRefreshTokensDoUsuarioComponent extends BaseComponent {

    // --- ENCERRA TODAS AS SESSÕES DO USUÁRIO: AO TROCAR/REDEFINIR A SENHA, DESATIVAR, MUDAR O PERFIL OU REUTILIZAR UM TOKEN JÁ USADO ---
    public void revogarTodosRefreshTokensUsuario(Usuario usuario) {
        em()
                .createQuery("update RefreshToken r set r.revogadoEm = :agora where r.usuario = :usuario and r.revogadoEm is null")
                .setParameter("agora", OffsetDateTime.now())
                .setParameter("usuario", usuario)
                .executeUpdate();
    }
}
