package erp.uniaura.arquitetura;

import cloudsupport.services.web.Ws;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

class GetNaoGravaTest {

    private static final Set<String> EXCECOES = Set.of("ExportarMeusDadosPessoaisWsV1");

    // --- GARANTE QUE NENHUM ENDPOINT GET CHAME SERVIÇO COM TRANSAÇÃO DE ESCRITA ---
    @Test
    void nenhumGetTemServicoQueGraveSemSerReadOnly() throws Exception {
        MockEnvironment ambiente = new MockEnvironment().withProperty("cloudsupport.annotations.enabled", "true");
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false, ambiente);

        scanner.addIncludeFilter(new AnnotationTypeFilter(Ws.class));

        List<String> violacoes = new ArrayList<>();
        int endpointsGet = 0;

        for (BeanDefinition definicao : scanner.findCandidateComponents("erp.uniaura.services.web")) {
            Class<?> ws = Class.forName(definicao.getBeanClassName());

            if (!temGet(ws) || EXCECOES.contains(ws.getSimpleName())) {
                continue;
            }

            endpointsGet++;

            Class<?> servico = Class.forName(ws.getName().replace("WsV1", "ServiceV1"));

            for (Method metodo : servico.getDeclaredMethods()) {
                Transactional transacional = metodo.getAnnotation(Transactional.class);

                if (transacional != null && !transacional.readOnly()) {
                    violacoes.add(ws.getSimpleName() + " é GET, mas " + servico.getSimpleName() + "." + metodo.getName() + " é @Transactional de escrita");
                }
            }
        }

        Assertions.assertTrue(endpointsGet > 50, "o teste devia ter achado dezenas de endpoints GET, achou " + endpointsGet);
        Assertions.assertEquals(List.of(), violacoes);
    }

    // --- INDICA SE O ENDPOINT TEM ALGUM MÉTODO ANOTADO COM @GetMapping ---
    private boolean temGet(Class<?> ws) {
        for (Method metodo : ws.getDeclaredMethods()) {
            if (metodo.isAnnotationPresent(GetMapping.class)) {
                return true;
            }
        }

        return false;
    }
}
