package erp.uniaura.services.web.contato;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@TesteDeIntegracao
class FormulariosPublicosSobCargaIntegracaoTest {

    private static final int REQUISICOES_SIMULTANEAS = 16;
    private static final long TEMPO_MAXIMO_EM_MS = 20_000;

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    @Autowired
    private LimitarRequisicoesComponent limitarRequisicoesComponent;

    private ApiDeTeste api;

    // --- CRIA A API, LIGA O LIMITE E LIMPA OS REGISTROS DE REQUISIÇÃO ---
    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);
        definirLimiteAtivo(true);
        cenario.limparRegistrosDeRequisicao("registrarMensagemDeContato|%");
    }

    // --- DESLIGA O LIMITE E LIMPA OS REGISTROS AO FINAL DE CADA TESTE ---
    @AfterEach
    void desligarOLimite() {
        definirLimiteAtivo(false);
        cenario.limparRegistrosDeRequisicao("registrarMensagemDeContato|%");
    }

    // --- LIGA OU DESLIGA O LIMITE DIRETO NO COMPONENTE REAL ---
    private void definirLimiteAtivo(boolean ativo) {
        Object alvo = AopTestUtils.getUltimateTargetObject(limitarRequisicoesComponent);

        ReflectionTestUtils.setField(alvo, "ativo", ativo);
    }

    // --- DEZESSEIS ENVIOS SIMULTÂNEOS NÃO TRAVAM O SERVIDOR NEM ESGOTAM O POOL ---
    @Test
    void dezesseisEnviosSimultaneosNaoTravamONemEsgotamOPool() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(REQUISICOES_SIMULTANEAS);
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<ResponseEntity<Map<String, Object>>>> futuros = new ArrayList<>();

        try {
            for (int i = 0; i < REQUISICOES_SIMULTANEAS; i++) {
                futuros.add(pool.submit(() -> {
                    largada.await();

                    return api.post("registrarMensagemDeContato", Map.of(
                            "nome", "Maria da Silva",
                            "email", "maria@exemplo.com",
                            "assunto", "FINANCEIRO",
                            "mensagem", "Gostaria de negociar a mensalidade de março."), null);
                }));
            }

            long inicio = System.currentTimeMillis();

            largada.countDown();

            int aceitas = 0;
            int barradas = 0;

            for (Future<ResponseEntity<Map<String, Object>>> futuro : futuros) {
                HttpStatus status = HttpStatus.valueOf(futuro.get().getStatusCode().value());

                Assertions.assertTrue(status == HttpStatus.OK || status == HttpStatus.TOO_MANY_REQUESTS,
                        "só 200 ou 429 são respostas válidas sob carga, mas veio " + status);

                if (status == HttpStatus.OK) {
                    aceitas++;
                } else {
                    barradas++;
                }
            }

            long duracao = System.currentTimeMillis() - inicio;

            Assertions.assertTrue(duracao < TEMPO_MAXIMO_EM_MS, "todas deviam responder rápido, mas levaram "
                    + duracao + " ms (pool esgotado?)");
            Assertions.assertEquals(5, aceitas, "o limite é de 5 por IP na hora");
            Assertions.assertEquals(REQUISICOES_SIMULTANEAS - 5, barradas);
        } finally {
            pool.shutdownNow();
        }
    }
}
