package erp.uniaura.infra.email;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

class EmailAposCommitPostProcessorTest {

    private List<String> enviados;
    private EmailService email;

    // --- MONTA UM EmailService GRAVADOR E O ENVOLVE COM O POST PROCESSOR ---
    @BeforeEach
    void preparar() {
        enviados = new ArrayList<>();

        InvocationHandler gravador = (proxy, metodo, argumentos) -> {
            enviados.add(metodo.getName() + ":" + argumentos[0]);

            return null;
        };

        EmailService real = (EmailService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {EmailService.class}, gravador);

        EmailService concreto = new EmailService() {
            // --- DELEGA O ENVIO DE SENHA TEMPORÁRIA AO GRAVADOR ---
            @Override
            public void enviarSenhaTemporaria(String destinatario, String nome, String senhaTemporaria) {
                real.enviarSenhaTemporaria(destinatario, nome, senhaTemporaria);
            }

            // --- DELEGA A NOTIFICAÇÃO DE MENSALIDADE ATRASADA AO GRAVADOR ---
            @Override
            public void notificarMensalidadeAtrasada(String destinatario, String nome, String competencia, BigDecimal valor) {
                real.notificarMensalidadeAtrasada(destinatario, nome, competencia, valor);
            }

            // --- DELEGA A NOTIFICAÇÃO DE EMPRÉSTIMO ATRASADO AO GRAVADOR ---
            @Override
            public void notificarEmprestimoAtrasado(String destinatario, String nome, String livroTitulo, int diasAtraso) {
                real.notificarEmprestimoAtrasado(destinatario, nome, livroTitulo, diasAtraso);
            }

            // --- DELEGA A NOTIFICAÇÃO DE EMPRÉSTIMO PRESTES A VENCER AO GRAVADOR ---
            @Override
            public void notificarEmprestimoPrestesAVencer(String destinatario, String nome, String livroTitulo, LocalDate vencimento) {
                real.notificarEmprestimoPrestesAVencer(destinatario, nome, livroTitulo, vencimento);
            }

            // --- DELEGA A NOTIFICAÇÃO DE MENSALIDADE A VENCER AO GRAVADOR ---
            @Override
            public void notificarMensalidadeAVencer(String destinatario, String nome, String competencia,
                        BigDecimal valor, LocalDate vencimento) {
                real.notificarMensalidadeAVencer(destinatario, nome, competencia, valor, vencimento);
            }

            // --- DELEGA A NOTIFICAÇÃO DE RESERVA DISPONÍVEL AO GRAVADOR ---
            @Override
            public void notificarReservaDisponivel(String destinatario, String nome, String livroTitulo, LocalDateTime prazoRetirada) {
                real.notificarReservaDisponivel(destinatario, nome, livroTitulo, prazoRetirada);
            }

            // --- DELEGA O ENVIO DE CÓDIGO DE RECUPERAÇÃO AO GRAVADOR ---
            @Override
            public void enviarCodigoDeRecuperacao(String destinatario, String nome, String codigo, int validadeMinutos) {
                real.enviarCodigoDeRecuperacao(destinatario, nome, codigo, validadeMinutos);
            }

            // --- DELEGA O ENVIO DE CONFIRMAÇÃO DE CADASTRO AO GRAVADOR ---
            @Override
            public void enviarConfirmacaoDeCadastro(String destinatario, String nome, String link, int validadeHoras) {
                real.enviarConfirmacaoDeCadastro(destinatario, nome, link, validadeHoras);
            }

            // --- DELEGA A NOTIFICAÇÃO DE NOTA LANÇADA AO GRAVADOR ---
            @Override
            public void notificarNotaLancada(String destinatario, String nome, String disciplina, BigDecimal valor) {
                real.notificarNotaLancada(destinatario, nome, disciplina, valor);
            }
        };

        email = (EmailService) new EmailAposCommitPostProcessor().postProcessAfterInitialization(concreto, "emailService");
    }

    // --- LIMPA A SINCRONIZAÇÃO DE TRANSAÇÃO AO FINAL DE CADA TESTE ---
    @AfterEach
    void limpar() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // --- SIMULA O FIM DA TRANSAÇÃO: CHAMA OS GANCHOS REGISTRADOS COMO O SPRING FARIA ---
    private void terminarTransacao(int status) {
        List<TransactionSynchronization> sincronizacoes = TransactionSynchronizationManager.getSynchronizations();

        if (status == TransactionSynchronization.STATUS_COMMITTED) {
            sincronizacoes.forEach(TransactionSynchronization::afterCommit);
        }

        sincronizacoes.forEach(sincronizacao -> sincronizacao.afterCompletion(status));
    }

    // --- SEM TRANSAÇÃO ENVIA NA HORA ---
    @Test
    void semTransacaoEnviaNaHora() {
        email.enviarSenhaTemporaria("a@exemplo.com", "Ana", "x");

        Assertions.assertEquals(List.of("enviarSenhaTemporaria:a@exemplo.com"), enviados);
    }

    // --- COM TRANSAÇÃO SÓ ENVIA DEPOIS DO COMMIT ---
    @Test
    void comTransacaoSoEnviaDepoisDoCommit() {
        TransactionSynchronizationManager.initSynchronization();

        email.enviarSenhaTemporaria("a@exemplo.com", "Ana", "x");

        Assertions.assertTrue(enviados.isEmpty(), "antes do commit nada pode sair");

        terminarTransacao(TransactionSynchronization.STATUS_COMMITTED);

        Assertions.assertEquals(List.of("enviarSenhaTemporaria:a@exemplo.com"), enviados);
    }

    // --- COM TRANSAÇÃO DESFEITA O E-MAIL NUNCA SAI ---
    @Test
    void comTransacaoDesfeitaOEmailNuncaSai() {
        TransactionSynchronizationManager.initSynchronization();

        email.notificarNotaLancada("a@exemplo.com", "Ana", "Cálculo", new BigDecimal("8.5"));
        email.enviarCodigoDeRecuperacao("a@exemplo.com", "Ana", "ABC", 15);

        terminarTransacao(TransactionSynchronization.STATUS_ROLLED_BACK);

        Assertions.assertTrue(enviados.isEmpty(), "rollback não pode deixar o aviso sair");
    }

    // --- VÁRIOS E-MAILS SAEM NA ORDEM EM QUE FORAM PEDIDOS ---
    @Test
    void variosEmailsSaemNaOrdemEmQueForamPedidos() {
        TransactionSynchronizationManager.initSynchronization();

        email.enviarSenhaTemporaria("1@exemplo.com", "A", "x");
        email.enviarSenhaTemporaria("2@exemplo.com", "B", "y");

        terminarTransacao(TransactionSynchronization.STATUS_COMMITTED);

        Assertions.assertEquals(List.of("enviarSenhaTemporaria:1@exemplo.com", "enviarSenhaTemporaria:2@exemplo.com"), enviados);
    }

    // --- NÃO EMBRULHA O QUE NÃO É EmailService ---
    @Test
    void naoEmbrulhaOQueNaoEhEmailService() {
        Object outro = new Object();

        Assertions.assertSame(outro, new EmailAposCommitPostProcessor().postProcessAfterInitialization(outro, "qualquer"));
    }
}
