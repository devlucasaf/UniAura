package erp.uniaura.services.web.certificado.verificarCertificado.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.CertificadoEmitido;

import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VerificarCertificadoServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    // --- VERIFICA A AUTENTICIDADE DO CERTIFICADO PELO CÓDIGO ---
    public VerificarCertificadoRetornoV1 verificar(VerificarCertificadoParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("verificarCertificado", 30, Duration.ofHours(1));

        return executarEmTransacaoComponent.executarSomenteLeitura(() -> verificarEmTransacao(params));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private VerificarCertificadoRetornoV1 verificarEmTransacao(VerificarCertificadoParamsV1 params) {
        List<CertificadoEmitido> encontrados = em()
                .createQuery("select c from CertificadoEmitido c where c.codigoVerificacao = :codigo", CertificadoEmitido.class)
                .setParameter("codigo", params.getCodigo())
                .getResultList();

        if (encontrados.isEmpty()) {
            throw new BusinessException("Código de verificação inválido ou não encontrado.");
        }

        CertificadoEmitido certificado = encontrados.get(0);

        VerificarCertificadoRetornoV1 retorno = new VerificarCertificadoRetornoV1();

        retorno.setAlunoNome(certificado.getAluno().getUsuario().getNome());
        retorno.setTipo(certificado.getTipo());
        retorno.setCodigoVerificacao(certificado.getCodigoVerificacao());
        retorno.setEmitidoPorNome(certificado.getEmitidoPor().getNome());
        retorno.setEmitidoEm(certificado.getEmitidoEm());

        return retorno;
    }
}
