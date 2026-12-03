package erp.uniaura.services.web.contato.registrarMensagemDeContato.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.MensagemContato;

import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RegistrarMensagemDeContatoServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    // --- GUARDA A MENSAGEM ENVIADA PELO FALE CONOSCO, SEM LOGIN ---
    public void registrar(RegistrarMensagemDeContatoParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("registrarMensagemDeContato", 5, Duration.ofHours(1));

        executarEmTransacaoComponent.executarSemRetorno(() -> registrarEmTransacao(params));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private void registrarEmTransacao(RegistrarMensagemDeContatoParamsV1 params) {
        MensagemContato mensagem = new MensagemContato();

        mensagem.setNome(params.getNome().trim());
        mensagem.setEmail(params.getEmail().trim().toLowerCase());
        mensagem.setTelefone(params.getTelefone() == null || params.getTelefone().isEmpty() ? null : params.getTelefone());
        mensagem.setAssunto(params.getAssunto());
        mensagem.setMensagem(params.getMensagem().trim());
        mensagem.persist();
    }
}
