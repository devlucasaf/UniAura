package erp.uniaura.services.common.atividadeComplementar;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.AtividadeComplementar;

import org.springframework.stereotype.Component;

@Component
public class BuscarAtividadeComplementarComponent extends BaseComponent {

    // --- BUSCA A ATIVIDADE COMPLEMENTAR PELO UID ---
    public AtividadeComplementar buscarPorUid(Long uid) {
        return findByUid(AtividadeComplementar.class, uid)
                .orElseThrow(() -> new BusinessException("Atividade complementar não encontrada."));
    }
}
