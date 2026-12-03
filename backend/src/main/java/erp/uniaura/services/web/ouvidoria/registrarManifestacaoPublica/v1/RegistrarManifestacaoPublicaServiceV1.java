package erp.uniaura.services.web.ouvidoria.registrarManifestacaoPublica.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.infra.protocolo.GeradorProtocolo;
import erp.uniaura.persistence.entities.Manifestacao;
import erp.uniaura.persistence.entities.StatusManifestacao;
import erp.uniaura.persistence.entities.TipoManifestacao;

import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RegistrarManifestacaoPublicaServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    private static final String PREFIXO_PROTOCOLO = "OUV";

    private static final int MAXIMO_DE_TENTATIVAS_DO_PROTOCOLO = 5;

    private static final int TAMANHO_DO_ASSUNTO = 120;

    private final GeradorProtocolo geradorProtocolo;

    // --- REGISTRA UMA MANIFESTAÇÃO FEITA PELO SITE, SEM LOGIN, GUARDANDO OS DADOS DE QUEM SE MANIFESTOU ---
    public RegistrarManifestacaoPublicaRetornoV1 registrar(RegistrarManifestacaoPublicaParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("registrarManifestacaoPublica", 5, Duration.ofHours(1));

        return executarEmTransacaoComponent.executar(() -> registrarEmTransacao(params));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private RegistrarManifestacaoPublicaRetornoV1 registrarEmTransacao(RegistrarManifestacaoPublicaParamsV1 params) {
        Manifestacao manifestacao = new Manifestacao();

        manifestacao.setProtocolo(gerarProtocoloUnico());
        manifestacao.setNomeSolicitante(params.getNome().trim());
        manifestacao.setCpfSolicitante(params.getCpf().replaceAll("\\D", ""));
        manifestacao.setEmailSolicitante(params.getEmail().trim().toLowerCase());
        manifestacao.setTelefoneSolicitante(params.getTelefone());
        manifestacao.setAnonima(false);
        manifestacao.setTipo(params.getTipo());
        manifestacao.setAssunto(montarAssunto(params));
        manifestacao.setDescricao(params.getMensagem().trim());
        manifestacao.setStatus(StatusManifestacao.ABERTA);
        manifestacao.persist();

        RegistrarManifestacaoPublicaRetornoV1 retorno = new RegistrarManifestacaoPublicaRetornoV1();

        retorno.setProtocolo(manifestacao.getProtocolo());

        return retorno;
    }

    // --- O FORMULÁRIO NÃO TEM ASSUNTO: USA O TIPO E O INÍCIO DA MENSAGEM ---
    private String montarAssunto(RegistrarManifestacaoPublicaParamsV1 params) {
        String inicio = params.getMensagem().trim().replaceAll("\\s+", " ");

        if (inicio.length() > TAMANHO_DO_ASSUNTO) {
            inicio = inicio.substring(0, TAMANHO_DO_ASSUNTO).trim() + "...";
        }

        return rotuloDoTipo(params.getTipo()) + " pelo site: " + inicio;
    }

    // --- CONVERTE O TIPO DA MANIFESTAÇÃO NO RÓTULO EXIBIDO ---
    private String rotuloDoTipo(TipoManifestacao tipo) {
        if (tipo == TipoManifestacao.ELOGIO) {
            return "Elogio";
        }

        if (tipo == TipoManifestacao.SUGESTAO) {
            return "Sugestão";
        }

        if (tipo == TipoManifestacao.RECLAMACAO) {
            return "Reclamação";
        }

        if (tipo == TipoManifestacao.DENUNCIA) {
            return "Denúncia";
        }

        return "Solicitação";
    }

    // --- SORTEIA UM PROTOCOLO ATÉ ENCONTRAR UM QUE AINDA NÃO ESTEJA EM USO ---
    private String gerarProtocoloUnico() {
        for (int tentativa = 0; tentativa < MAXIMO_DE_TENTATIVAS_DO_PROTOCOLO; tentativa++) {
            String protocolo = geradorProtocolo.gerarProtocolo(PREFIXO_PROTOCOLO);

            Long emUso = em()
                    .createQuery("select count(m) from Manifestacao m where m.protocolo = :protocolo", Long.class)
                    .setParameter("protocolo", protocolo)
                    .getSingleResult();

            if (emUso == 0) {
                return protocolo;
            }
        }

        throw new BusinessException("Não foi possível gerarProtocolo um número de protocolo. Tente novamente.");
    }
}
