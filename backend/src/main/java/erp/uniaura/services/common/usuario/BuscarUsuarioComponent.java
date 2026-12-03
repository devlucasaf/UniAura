package erp.uniaura.services.common.usuario;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

@Component
public class BuscarUsuarioComponent extends BaseComponent {

    // --- O USUÁRIO DO TOKEN: A CLAIM user_id TRAZ O uid ---
    public Usuario buscarAutenticadoPorUid(Long uid) {
        return findByUid(Usuario.class, uid)
                .orElseThrow(() -> new BusinessException("Usuário autenticado não identificado."));
    }

    // --- PELO uid, QUE É O IDENTIFICADOR PÚBLICO INFORMADO PELA EQUIPE NAS FUNCIONALIDADES ---
    public Usuario buscarPorUid(Long uid) {
        return findByUid(Usuario.class, uid)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado."));
    }
}
