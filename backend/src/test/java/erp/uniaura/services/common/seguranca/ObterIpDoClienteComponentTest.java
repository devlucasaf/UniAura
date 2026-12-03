package erp.uniaura.services.common.seguranca;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class ObterIpDoClienteComponentTest {

    private final ObterIpDoClienteComponent componente = new ObterIpDoClienteComponent();

    // --- LIMPA O CONTEXTO DE REQUISIÇÃO APÓS CADA TESTE ---
    @AfterEach
    void limpar() {
        RequestContextHolder.resetRequestAttributes();
    }

    // --- MONTA UMA REQUISIÇÃO FALSA COM IP REMOTO E X-FORWARDED-FOR OPCIONAL ---
    private void requisicaoDe(String enderecoRemoto, String xForwardedFor) {
        MockHttpServletRequest requisicao = new MockHttpServletRequest();

        requisicao.setRemoteAddr(enderecoRemoto);

        if (xForwardedFor != null) {
            requisicao.addHeader("X-Forwarded-For", xForwardedFor);
        }

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requisicao));
    }

    // --- USA O ENDEREÇO DA CONEXÃO COMO IP ---
    @Test
    void usaOEnderecoDaConexao() {
        requisicaoDe("203.0.113.9", null);

        Assertions.assertEquals("203.0.113.9", componente.obterIPRequisicao());
    }

    // --- CABEÇALHO X-FORWARDED-FOR FORJADO NÃO MUDA O IP ---
    @Test
    void cabecalhoForjadoNaoMudaOIp() {
        requisicaoDe("203.0.113.9", "1.2.3.4");

        Assertions.assertEquals("203.0.113.9", componente.obterIPRequisicao());
    }

    // --- CABEÇALHO COM VÁRIOS ENDEREÇOS FORJADOS NÃO MUDA O IP ---
    @Test
    void cabecalhoComVariosEnderecosForjadosNaoMudaOIp() {
        requisicaoDe("203.0.113.9", "10.0.0.1, 10.0.0.2, 10.0.0.3");

        Assertions.assertEquals("203.0.113.9", componente.obterIPRequisicao());
    }

    // --- FORA DE UMA REQUISIÇÃO DEVOLVE "desconhecido" ---
    @Test
    void foraDeUmaRequisicaoDevolveDesconhecido() {
        RequestContextHolder.resetRequestAttributes();

        Assertions.assertEquals("desconhecido", componente.obterIPRequisicao());
    }
}
