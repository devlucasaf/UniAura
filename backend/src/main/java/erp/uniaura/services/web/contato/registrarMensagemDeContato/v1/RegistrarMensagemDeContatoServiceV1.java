package erp.uniaura.services.web.contato.registrarMensagemDeContato.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.MensagemContato;

import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RegistrarMensagemDeContatoServiceV1 extends BaseService {

    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    // --- GUARDA A MENSAGEM ENVIADA PELO FALE CONOSCO, SEM LOGIN ---
    @Transactional
    public void registrar(RegistrarMensagemDeContatoParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("registrarMensagemDeContato", 5, Duration.ofHours(1));

        MensagemContato mensagem = new MensagemContato();

        mensagem.setNome(params.getNome().trim());
        mensagem.setEmail(params.getEmail().trim().toLowerCase());
        mensagem.setTelefone(params.getTelefone() == null || params.getTelefone().isEmpty() ? null : params.getTelefone());
        mensagem.setAssunto(params.getAssunto());
        mensagem.setMensagem(params.getMensagem().trim());
        mensagem.persist();
    }
}
