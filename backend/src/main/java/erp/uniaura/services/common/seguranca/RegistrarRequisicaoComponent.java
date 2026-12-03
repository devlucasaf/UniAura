package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.RegistroDeRequisicao;
import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class RegistrarRequisicaoComponent extends BaseComponent {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;

    // --- A TENTATIVA FICA REGISTRADA MESMO QUE A FUNCIONALIDADE FALHE E DESFAÇA A SUA ---
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarTransacaoPropriaRequisicao(String chave, int maximo, Duration janela) {
        obterLockExclusivoComponent.obter("uniaura:limite:" + chave);

        Long recentes = em()
                .createQuery("select count(r) from RegistroDeRequisicao r where r.chave = :chave and r.criadoEm >= :desde", Long.class)
                .setParameter("chave", chave)
                .setParameter("desde", LocalDateTime.now().minus(janela))
                .getSingleResult();

        if (recentes >= maximo) {
            throw new ExcessoDeRequisicoesException();
        }

        RegistroDeRequisicao registroDeRequisicao = new RegistroDeRequisicao();

        registroDeRequisicao.setChave(chave);
        registroDeRequisicao.persist();
    }

    // --- ZERA O CONTADOR DE UMA CHAVE, EM TRANSAÇÃO PRÓPRIA (EX.: LOGIN CERTO LIMPA AS TENTATIVAS ANTERIORES DAQUELE E-MAIL) ---
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void apagarTransacaoPropriaRegistros(String chave) {
        em()
                .createQuery("delete from RegistroDeRequisicao r where r.chave = :chave")
                .setParameter("chave", chave)
                .executeUpdate();
    }
}
