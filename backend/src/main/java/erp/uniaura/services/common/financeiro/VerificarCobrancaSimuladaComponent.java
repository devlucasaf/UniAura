package erp.uniaura.services.common.financeiro;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// --- BOLETO E PIX DESTE SISTEMA SÃO SIMULAÇÃO: SÓ FUNCIONAM ONDE A SIMULAÇÃO ESTÁ LIGADA (PERFIS local E test) ---
// Um boleto de verdade exige convênio com o banco (carteira, convênio, nosso número registrado e dígitos verificadores da FEBRABAN) e um Pix
// de verdade exige a chave e o payload EMV com CRC16. Sem isso, o código "parece" um boleto ou um Pix mas nenhum banco o aceita, e quem
// pagasse acreditando nele ficaria devendo. Fora do desenvolvimento, é melhor dizer que não está disponível do que entregar um código falso.
@Component
public class VerificarCobrancaSimuladaComponent extends BaseComponent {

    @Value("${uniaura.financeiro.simulacao-de-cobranca:false}")
    private boolean ativa;

    // --- RECUSA A GERAÇÃO QUANDO A SIMULAÇÃO ESTÁ DESLIGADA ---
    public void validar() {
        if (!ativa) {
            throw new BusinessException("Boleto e Pix ainda não estão disponíveis: a integração bancária não foi configurada.");
        }
    }
}
