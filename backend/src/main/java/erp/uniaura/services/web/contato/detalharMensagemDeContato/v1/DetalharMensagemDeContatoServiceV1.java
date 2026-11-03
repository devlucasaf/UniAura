package erp.uniaura.services.web.contato.detalharMensagemDeContato.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.MensagemContato;
import erp.uniaura.services.common.contato.BuscarMensagemDeContatoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DetalharMensagemDeContatoServiceV1 extends BaseService {

    private final BuscarMensagemDeContatoComponent buscarMensagemDeContatoComponent;

    // --- DEVOLVE A MENSAGEM COMPLETA, COM QUEM A MARCOU COMO RESPONDIDA ---
    @Transactional(readOnly = true)
    public DetalharMensagemDeContatoRetornoV1 detalhar(DetalharMensagemDeContatoParamsV1 params) {
        MensagemContato mensagem = buscarMensagemDeContatoComponent.buscarPorUid(params.getUid());

        DetalharMensagemDeContatoRetornoV1 retorno = new DetalharMensagemDeContatoRetornoV1();

        retorno.setUid(mensagem.getUid());
        retorno.setNome(mensagem.getNome());
        retorno.setEmail(mensagem.getEmail());
        retorno.setTelefone(mensagem.getTelefone());
        retorno.setAssunto(mensagem.getAssunto());
        retorno.setMensagem(mensagem.getMensagem());
        retorno.setCriadoEm(mensagem.getCriadoEm());
        retorno.setRespondidaEm(mensagem.getRespondidaEm());

        if (mensagem.getRespondidaPor() != null) {
            retorno.setRespondidaPorNome(mensagem.getRespondidaPor().getNome());
        }

        return retorno;
    }
}
