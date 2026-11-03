package erp.uniaura.services.common.contato;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.MensagemContato;

import org.springframework.stereotype.Component;

@Component
public class BuscarMensagemDeContatoComponent extends BaseComponent {

    // --- BUSCA A MENSAGEM DO FALE CONOSCO PELO UID ---
    public MensagemContato buscarPorUid(Long uid) {
        return findByUid(MensagemContato.class, uid)
                .orElseThrow(() -> new BusinessException("Mensagem de contato não encontrada."));
    }
}
