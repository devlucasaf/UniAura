package erp.uniaura.infra.email;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

@Slf4j
@Component
public class EmailAposCommitPostProcessor implements BeanPostProcessor {

    // --- ENVOLVE O EmailService NUM PROXY QUE ADIA O ENVIO PARA DEPOIS DO COMMIT ---
    @Override
    public Object postProcessAfterInitialization(Object bean, String nomeDoBean) {
        if (!(bean instanceof EmailService) || Proxy.isProxyClass(bean.getClass())) {
            return bean;
        }

        InvocationHandler adiador = (proxy, metodo, argumentos) -> {
            if (!TransactionSynchronizationManager.isSynchronizationActive()) {
                return executar(bean, metodo, argumentos);
            }

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        executar(bean, metodo, argumentos);
                    } catch (Throwable falha) {
                        log.error("Falha ao enviar e-mail ({}) depois do commit: {}", metodo.getName(), falha.getMessage());
                    }
                }
            });

            return null;
        };

        return Proxy.newProxyInstance(bean.getClass().getClassLoader(), new Class<?>[] {EmailService.class}, adiador);
    }

    // --- INVOCA O MÉTODO REAL, DESEMBRULHANDO A EXCEÇÃO DE REFLEXÃO ---
    private Object executar(Object alvo, java.lang.reflect.Method metodo, Object[] argumentos) throws Throwable {
        try {
            return metodo.invoke(alvo, argumentos);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }
}
