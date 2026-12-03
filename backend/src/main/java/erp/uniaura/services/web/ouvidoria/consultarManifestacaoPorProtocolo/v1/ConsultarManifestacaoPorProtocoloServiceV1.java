package erp.uniaura.services.web.ouvidoria.consultarManifestacaoPorProtocolo.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Manifestacao;
import erp.uniaura.persistence.entities.RespostaManifestacao;

import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultarManifestacaoPorProtocoloServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    private static final String MENSAGEM_NAO_ENCONTRADA = "Não encontramos uma manifestação com esse protocolo e CPF.";

    // --- QUEM SE MANIFESTOU ACOMPANHA O ANDAMENTO COM O PROTOCOLO E O PRÓPRIO CPF, SEM PRECISAR DE LOGIN ---
    public ConsultarManifestacaoPorProtocoloRetornoV1 consultar(ConsultarManifestacaoPorProtocoloParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("consultarManifestacaoPorProtocolo", 20, Duration.ofMinutes(15));
        limitarRequisicoesComponent.limitarPorAlvo("consultarManifestacaoPorProtocolo", params.getProtocolo(), 5, Duration.ofMinutes(15));

        return executarEmTransacaoComponent.executarSomenteLeitura(() -> consultarEmTransacao(params));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private ConsultarManifestacaoPorProtocoloRetornoV1 consultarEmTransacao(ConsultarManifestacaoPorProtocoloParamsV1 params) {
        String cpfInformado = params.getCpf().replaceAll("\\D", "");

        List<Manifestacao> encontradas = em()
                .createQuery("select m from Manifestacao m where m.protocolo = :protocolo", Manifestacao.class)
                .setParameter("protocolo", params.getProtocolo().trim().toUpperCase())
                .getResultList();

        // --- A MESMA MENSAGEM PARA PROTOCOLO INEXISTENTE E CPF ERRADO, PARA NÃO REVELAR QUAIS PROTOCOLOS EXISTEM ---
        if (encontradas.isEmpty()) {
            throw new BusinessException(MENSAGEM_NAO_ENCONTRADA);
        }

        Manifestacao manifestacao = encontradas.get(0);

        if (!cpfInformado.equals(cpfDoAutor(manifestacao))) {
            throw new BusinessException(MENSAGEM_NAO_ENCONTRADA);
        }

        List<RespostaManifestacao> visiveis = em()
                .createQuery("select r from RespostaManifestacao r where r.manifestacao = :manifestacao and r.visivelParaAutor = true order by r.criadoEm", RespostaManifestacao.class)
                .setParameter("manifestacao", manifestacao)
                .getResultList();

        List<ConsultarManifestacaoPorProtocoloRespostaRetornoV1> respostas = new ArrayList<>();

        for (RespostaManifestacao resposta : visiveis) {
            ConsultarManifestacaoPorProtocoloRespostaRetornoV1 item = new ConsultarManifestacaoPorProtocoloRespostaRetornoV1();

            item.setMensagem(resposta.getMensagem());
            item.setStatusNovo(resposta.getStatusNovo());
            item.setCriadoEm(resposta.getCriadoEm());
            respostas.add(item);
        }

        ConsultarManifestacaoPorProtocoloRetornoV1 retorno = new ConsultarManifestacaoPorProtocoloRetornoV1();

        retorno.setProtocolo(manifestacao.getProtocolo());
        retorno.setTipo(manifestacao.getTipo());
        retorno.setStatus(manifestacao.getStatus());
        retorno.setAssunto(manifestacao.getAssunto());
        retorno.setDescricao(manifestacao.getDescricao());
        retorno.setCriadoEm(manifestacao.getCriadoEm());
        retorno.setPrazoResposta(manifestacao.getPrazoResposta());
        retorno.setRespondidoEm(manifestacao.getRespondidoEm());
        retorno.setRespostaFinal(manifestacao.getRespostaFinal());
        retorno.setRespostas(respostas);

        return retorno;
    }

    // --- CPF (SÓ DÍGITOS) GUARDADO NA MANIFESTAÇÃO: O DO SOLICITANTE DO SITE OU O DO USUÁRIO QUE A ABRIU LOGADO ---
    private String cpfDoAutor(Manifestacao manifestacao) {
        String cpf = manifestacao.getCpfSolicitante();

        if (cpf == null && manifestacao.getAutor() != null) {
            cpf = manifestacao.getAutor().getCpf();
        }

        if (cpf == null) {
            return "";
        }

        return cpf.replaceAll("\\D", "");
    }
}
