package erp.uniaura.services.common.notificacao;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Notificacao;

import org.springframework.stereotype.Component;

@Component
public class BuscarNotificacaoComponent extends BaseComponent {

    // --- BUSCA A NOTIFICAÇÃO PELO UID ---
    public Notificacao buscarPorUid(Long uid) {
        return findByUid(Notificacao.class, uid)
                .orElseThrow(() -> new BusinessException("Notificação não encontrada."));
    }
}
