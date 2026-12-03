package erp.uniaura.infra.email;

import erp.uniaura.TesteDeIntegracao;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Proxy;

@TesteDeIntegracao
class EmailNoContextoIntegracaoTest {

    @Autowired
    private EmailService emailService;

    // --- GARANTE QUE O EmailService INJETADO É O PROXY DO POST PROCESSOR ---
    @Test
    void emailServiceDoContextoEhOAdiadorDeEnvio() {
        Assertions.assertTrue(Proxy.isProxyClass(emailService.getClass()),
                "o EmailService injetado deve ser o proxy do EmailAposCommitPostProcessor, mas é "
                        + emailService.getClass().getName());
    }
}
