package erp.uniaura.services.common.calendario;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.EventoAcademico;

import org.springframework.stereotype.Component;

@Component
public class ContarInscritosDoEventoComponent extends BaseComponent {

    // --- QUANTAS PESSOAS JÁ SE INSCREVERAM NO EVENTO ---
    public long contar(EventoAcademico evento) {
        return em()
                .createQuery("select count(i) from InscricaoEvento i where i.evento = :evento", Long.class)
                .setParameter("evento", evento)
                .getSingleResult();
    }
}
