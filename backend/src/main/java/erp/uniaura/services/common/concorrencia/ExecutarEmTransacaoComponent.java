package erp.uniaura.services.common.concorrencia;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

// --- ABRE A TRANSAÇÃO DEPOIS DE QUEM CHAMA, E NÃO ANTES: PARA SERVIÇOS QUE PRECISAM FAZER ALGO EM TRANSAÇÃO PRÓPRIA ANTES DE COMEÇAR O TRABALHO ---
// O caso típico é o limite de requisições dos formulários públicos: ele grava em transação própria (REQUIRES_NEW), o que exige uma SEGUNDA
// conexão do pool. Se o serviço inteiro já estiver dentro de um @Transactional, cada requisição segura uma conexão esperando a outra e, com
// tantas requisições em andamento quanto conexões no pool, todas travam até o tempo limite do pool.
// Por isso esses serviços não têm @Transactional: aplicam o limite e só então chamam um destes métodos para o trabalho em si.
@Component
@RequiredArgsConstructor
public class ExecutarEmTransacaoComponent extends BaseComponent {

    private final TransactionTemplate transactionTemplate;

    // --- EXECUTA O TRABALHO NUMA TRANSAÇÃO NOVA; QUALQUER EXCEÇÃO DESFAZ TUDO (COMO UM @Transactional COMUM) ---
    public <T> T executar(Supplier<T> trabalho) {
        return transactionTemplate.execute(status -> trabalho.get());
    }

    // --- O MESMO, SEM RETORNO ---
    public void executarSemRetorno(Runnable trabalho) {
        transactionTemplate.executeWithoutResult(status -> trabalho.run());
    }

    // --- EXECUTA O TRABALHO NUMA TRANSAÇÃO SOMENTE DE LEITURA ---
    public <T> T executarSomenteLeitura(Supplier<T> trabalho) {
        TransactionTemplate leitura = new TransactionTemplate(transactionTemplate.getTransactionManager());

        leitura.setReadOnly(true);

        return leitura.execute(status -> trabalho.get());
    }

    // --- COMO O @Transactional(noRollbackFor = BusinessException.class): UMA RECUSA DE NEGÓCIO NÃO DESFAZ O QUE FOI GRAVADO ANTES DELA ---
    // (USADO ONDE A TENTATIVA ERRADA PRECISA FICAR CONTADA NO BANCO, COMO O CÓDIGO DE RECUPERAÇÃO DE SENHA E O LINK DE CONFIRMAÇÃO.)
    // A transação é confirmada e a exceção é lançada para quem chamou DEPOIS do commit.
    public <T> T executarConfirmandoMesmoQuandoNegocioRecusa(Supplier<T> trabalho) {
        AtomicReference<BusinessException> recusa = new AtomicReference<>();

        T resultado = transactionTemplate.execute(status -> {
            try {
                return trabalho.get();
            } catch (BusinessException ex) {
                recusa.set(ex);

                return null;
            }
        });

        if (recusa.get() != null) {
            throw recusa.get();
        }

        return resultado;
    }

    // --- A VERSÃO SEM RETORNO DE executarConfirmandoMesmoQuandoNegocioRecusa ---
    public void executarConfirmandoMesmoQuandoNegocioRecusaSemRetorno(Runnable trabalho) {
        executarConfirmandoMesmoQuandoNegocioRecusa(() -> {
            trabalho.run();

            return null;
        });
    }
}
