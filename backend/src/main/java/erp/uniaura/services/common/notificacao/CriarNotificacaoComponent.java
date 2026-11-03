package erp.uniaura.services.common.notificacao;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.Notificacao;
import erp.uniaura.persistence.entities.TipoNotificacao;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

@Component
public class CriarNotificacaoComponent extends BaseComponent {

    // --- GRAVA UMA NOTIFICAÇÃO NA TRANSAÇÃO DE QUEM CHAMOU, DE MODO QUE ELA SÓ EXISTE SE O FATO QUE A GEROU TAMBÉM EXISTIR ---
    public void criar(Usuario usuario, TipoNotificacao tipo, String titulo, String texto, String link) {
        Notificacao notificacao = new Notificacao();

        notificacao.setUsuario(usuario);
        notificacao.setTipo(tipo);
        notificacao.setTitulo(titulo);
        notificacao.setTexto(texto);
        notificacao.setLink(link);
        notificacao.persist();
    }
}
