package erp.uniaura.services.common.concorrencia;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// --- LOCK DE APLICAÇÃO NO SQL SERVER (sp_getapplock), POR CHAVE DE NEGÓCIO, ATÉ O FIM DA TRANSAÇÃO ---
// @Transactional sozinho NÃO impede que duas requisições leiam "tem vaga" ao mesmo tempo e gravem as duas. Trava em JVM (synchronized)
// também não: com mais de uma instância da aplicação ela não enxerga a outra. O lock no banco vale para todas as instâncias e é
// liberado no commit ou no rollback, sem ninguém precisar lembrar de soltá-lo.
//
// COMO USAR: chamar ANTES de ler o que vai ser decidido. Entidades carregadas antes do lock podem estar velhas (cache do Hibernate):
// quem esperou o lock só enxerga o que o outro gravou se ler depois dele. Por isso as chaves vêm dos uids da requisição, e a busca
// da entidade vem depois do lock.
//
// CHAVE: "uniaura:<assunto>:<recurso>:<identificador>", por exemplo "uniaura:matricula:turma:42".
@Component
public class ObterLockExclusivoComponent extends BaseComponent {

    private static final int ESPERA_EM_MS = 5000;

    // --- OBTÉM O LOCK EXCLUSIVO DA CHAVE; ESPERA ATÉ 5 s E, SE NÃO CONSEGUIR, RECUSA COM UMA MENSAGEM AMIGÁVEL ---
    @Transactional(propagation = Propagation.MANDATORY)
    public void obter(String recurso) {
        // --- O sp_getapplock COM DONO "Transaction" EXIGE UMA TRANSAÇÃO ABERTA NO SQL SERVER. COM autocommit DESLIGADO, O DRIVER SÓ A ABRE ---
        // NO PRIMEIRO COMANDO QUE TOCA UMA TABELA; SEM ISTO A TRAVA DEVOLVE -999 SEMPRE. UM "BEGIN TRANSACTION" MANUAL NÃO SERVE: CONTA DUAS VEZES
        // (@@TRANCOUNT = 2) E O commit DO JDBC DESFAZ SÓ UMA, DEIXANDO A TRAVA PRESA NA CONEXÃO DO POOL. ESTA CONSULTA NÃO TRAZ LINHA NENHUMA.
        em().createNativeQuery("SELECT TOP 0 id FROM RegistroDeRequisicao").getResultList();

        Number resultado = (Number) em()
                .createNativeQuery("DECLARE @resultado int; EXEC @resultado = sp_getapplock @Resource = :recurso, @LockMode = 'Exclusive', "
                        + "@LockOwner = 'Transaction', @LockTimeout = " + ESPERA_EM_MS + "; SELECT @resultado;")
                .setParameter("recurso", recurso)
                .getSingleResult();

        // --- -1 TIMEOUT, -2 CANCELADA, -3 VÍTIMA DE DEADLOCK, -999 ERRO DE PARÂMETRO OU DE CHAMADA; O CÓDIGO VAI PARA O LOG, NÃO PARA O USUÁRIO ---
        if (resultado.intValue() < 0) {
            logger.warn("sp_getapplock devolveu {} para o recurso {}", resultado.intValue(), recurso);

            throw new BusinessException("Outra operação está em andamento. Tente novamente.");
        }
    }
}
