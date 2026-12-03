package erp.uniaura.services.web.notificacao.marcarNotificacaoComoLida.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Notificacao;
import erp.uniaura.services.common.notificacao.BuscarNotificacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MarcarNotificacaoComoLidaServiceV1 extends BaseService {

    private final BuscarNotificacaoComponent buscarNotificacaoComponent;

    // --- MARCA COMO LIDA UMA NOTIFICAÇÃO DO PRÓPRIO USUÁRIO; MARCAR DE NOVO NÃO FAZ NADA ---
    @Transactional
    public void marcar(Long usuarioUid, MarcarNotificacaoComoLidaParamsV1 params) {
        Notificacao notificacao = buscarNotificacaoComponent.buscarPorUid(params.getUid());

        if (!notificacao.getUsuario().getUid().equals(usuarioUid)) {
            throw new BusinessException("Notificação não encontrada.");
        }

        if (notificacao.getLidaEm() == null) {
            notificacao.setLidaEm(LocalDateTime.now());
        }
    }
}
