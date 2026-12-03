package erp.uniaura.services.web.contato.marcarMensagemDeContatoComoRespondida.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.MensagemContato;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.contato.BuscarMensagemDeContatoComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MarcarMensagemDeContatoComoRespondidaServiceV1 extends BaseService {

    private final BuscarUsuarioComponent buscarUsuarioComponent;

    private final BuscarMensagemDeContatoComponent buscarMensagemDeContatoComponent;

    // --- REGISTRA QUEM RESPONDEU A MENSAGEM E QUANDO ---
    @Transactional
    public void marcar(Long usuarioUid, MarcarMensagemDeContatoComoRespondidaParamsV1 params) {
        MensagemContato mensagem = buscarMensagemDeContatoComponent.buscarPorUid(params.getUid());

        if (mensagem.getRespondidaEm() != null) {
            throw new BusinessException("Esta mensagem já foi marcada como respondida.");
        }

        mensagem.setRespondidaEm(LocalDateTime.now());
        mensagem.setRespondidaPor(buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid));
    }
}
