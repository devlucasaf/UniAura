package erp.uniaura.services.common.autenticacao;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class InvalidarPedidosDeRecuperacaoComponent extends BaseComponent {

    // --- ENCERRA TODOS OS PEDIDOS AINDA VÁLIDOS DO USUÁRIO ---
    public void invalidarPedidosPendentes(Usuario usuario) {
        em()
                .createQuery("update PedidoRecuperacaoSenha p set p.consumidoEm = :agora where p.usuario = :usuario and p.consumidoEm is null")
                .setParameter("agora", OffsetDateTime.now())
                .setParameter("usuario", usuario)
                .executeUpdate();
    }
}
