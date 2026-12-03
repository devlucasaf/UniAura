package erp.uniaura.services.web.financeiro.obterBoletoDaMensalidade.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Mensalidade;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.financeiro.BuscarMensalidadeComponent;
import erp.uniaura.services.common.financeiro.CalcularMultaDaMensalidadeComponent;
import erp.uniaura.services.common.financeiro.VerificarAcessoAMensalidadeComponent;
import erp.uniaura.services.common.financeiro.VerificarMensalidadeEmAbertoComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.financeiro.VerificarCobrancaSimuladaComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ObterBoletoDaMensalidadeServiceV1 extends BaseService {

    private final VerificarCobrancaSimuladaComponent verificarCobrancaSimuladaComponent;
    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final BuscarMensalidadeComponent buscarMensalidadeComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final VerificarAcessoAMensalidadeComponent verificarAcessoAMensalidadeComponent;
    private final VerificarMensalidadeEmAbertoComponent verificarMensalidadeEmAbertoComponent;
    private final CalcularMultaDaMensalidadeComponent calcularMultaDaMensalidadeComponent;

    // --- GERA O BOLETO DA MENSALIDADE EM ABERTO COM O VALOR ATUALIZADO ---
    @Transactional(readOnly = true)
    public ObterBoletoDaMensalidadeRetornoV1 gerar(Long usuarioUid, ObterBoletoDaMensalidadeParamsV1 params) {
        Mensalidade mensalidade = buscarMensalidadeComponent.buscarPorUid(params.getUid());
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        verificarAcessoAMensalidadeComponent.validar(mensalidade, autenticado);
        verificarMensalidadeEmAbertoComponent.validar(mensalidade);

        BigDecimal valorTotal = calcularMultaDaMensalidadeComponent.calcularValorTotal(mensalidade);
        // --- SIMULAÇÃO: SÓ NO AMBIENTE QUE A LIGA; E O "NOSSO NÚMERO" É O UID PÚBLICO DA MENSALIDADE, NUNCA O ID SEQUENCIAL DO BANCO ---
        verificarCobrancaSimuladaComponent.validar();

        long centavos = valorTotal.multiply(CEM).longValue();
        long nossoNumero = mensalidade.getUid();

        String codigoBarras = "%03d9%01d%010d%010d%010d"
                .formatted(237, 9, centavos, nossoNumero, nossoNumero * 7 + 13);

        String linhaDigitavel = "%s.%s %s.%s %s.%s %s %s".formatted(
                codigoBarras.substring(0, 5),
                codigoBarras.substring(5, 10),
                codigoBarras.substring(10, 15),
                codigoBarras.substring(15, 21),
                codigoBarras.substring(21, 26),
                codigoBarras.substring(26, 32),
                codigoBarras.substring(32, 33),
                codigoBarras.substring(33)
        );

        ObterBoletoDaMensalidadeRetornoV1 retorno = new ObterBoletoDaMensalidadeRetornoV1();

        retorno.setLinhaDigitavel(linhaDigitavel);
        retorno.setCodigoBarras(codigoBarras);
        retorno.setValor(valorTotal);
        retorno.setVencimento(mensalidade.getVencimento());
        retorno.setSimulacao(true);

        return retorno;
    }
}
