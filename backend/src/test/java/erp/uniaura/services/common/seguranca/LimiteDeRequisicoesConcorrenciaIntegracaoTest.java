package erp.uniaura.services.common.seguranca;

import erp.uniaura.TesteDeIntegracao;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

@TesteDeIntegracao
class LimiteDeRequisicoesConcorrenciaIntegracaoTest {

    private static final int REQUISICOES = 20;
    private static final int LIMITE = 5;

    @Autowired
    private RegistrarRequisicaoComponent registrarRequisicaoComponent;

    // --- VINTE REQUISIÇÕES SIMULTÂNEAS DEVEM DEIXAR PASSAR EXATAMENTE O LIMITE ---
    @Test
    void vinteRequisicoesSimultaneasPassamExatamenteOLimite() throws Exception {
        String chave = "teste-concorrencia|" + UUID.randomUUID();
        ExecutorService pool = Executors.newFixedThreadPool(REQUISICOES);
        CountDownLatch largada = new CountDownLatch(1);
        AtomicInteger passaram = new AtomicInteger();
        AtomicInteger barradas = new AtomicInteger();
        List<Future<?>> tarefas = new ArrayList<>();

        for (int i = 0; i < REQUISICOES; i++) {
            tarefas.add(pool.submit(() -> {
                largada.await();

                try {
                    registrarRequisicaoComponent.registrarTransacaoPropriaRequisicao(chave, LIMITE, Duration.ofHours(1));
                    passaram.incrementAndGet();
                } catch (ExcessoDeRequisicoesException excecao) {
                    barradas.incrementAndGet();
                }

                return null;
            }));
        }

        largada.countDown();

        for (Future<?> tarefa : tarefas) {
            tarefa.get();
        }

        pool.shutdown();

        Assertions.assertEquals(LIMITE, passaram.get(), "só o limite pode passar, por mais simultâneas que sejam as requisições");
        Assertions.assertEquals(REQUISICOES - LIMITE, barradas.get());
    }
}
