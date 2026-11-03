package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.RegistroDeRequisicao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class RegistrarRequisicaoComponent extends BaseComponent {

    // --- TRANSAÇÃO PRÓPRIA ---
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(String chave, int maximo, Duration janela) {
        Long recentes = em()
                .createQuery("select count(r) from RegistroDeRequisicao r where r.chave = :chave and r.criadoEm >= :desde", Long.class)
                .setParameter("chave", chave)
                .setParameter("desde", LocalDateTime.now().minus(janela))
                .getSingleResult();

        if (recentes >= maximo) {
            throw new ExcessoDeRequisicoesException();
        }

        RegistroDeRequisicao registro = new RegistroDeRequisicao();

        registro.setChave(chave);
        registro.persist();
    }
}
