package erp.uniaura.services.common.biblioteca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.Reserva;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusReserva;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ExpirarReservasNaoRetiradasComponent extends BaseComponent {

    private final ReordenarFilaDeReservasComponent reordenarFilaDeReservasComponent;
    private final DestinarExemplarNaFilaComponent destinarExemplarNaFilaComponent;

    // --- RESERVAS CUJO PRAZO DE RETIRADA PASSOU EXPIRAM, E O EXEMPLAR VAI PARA O PRÓXIMO DA FILA OU FICA DISPONÍVEL ---
    @Transactional
    public int expirar() {
        List<Reserva> expiradas = em()
                .createQuery("select r from Reserva r where r.status = :status and r.prazoRetirada < :agora", Reserva.class)
                .setParameter("status", StatusReserva.AGUARDANDO)
                .setParameter("agora", LocalDateTime.now())
                .getResultList();

        for (Reserva reserva : expiradas) {
            reserva.setStatus(StatusReserva.EXPIRADA);
            reserva.merge();

            reordenarFilaDeReservasComponent.reordenar(reserva.getLivro());
            liberarExemplarDaReservaExpirada(reserva);
        }

        return expiradas.size();
    }

    // --- O EXEMPLAR QUE ESTAVA RESERVADO PARA QUEM NÃO RETIROU VAI PARA O PRÓXIMO DA FILA QUE AINDA NÃO TEM EXEMPLAR, OU FICA DISPONÍVEL ---
    private void liberarExemplarDaReservaExpirada(Reserva reserva) {
        List<Exemplar> reservados = em()
                .createQuery("select e from Exemplar e where e.livro = :livro and e.status = :status", Exemplar.class)
                .setParameter("livro", reserva.getLivro())
                .setParameter("status", StatusExemplar.RESERVADO)
                .setMaxResults(1)
                .getResultList();

        if (!reservados.isEmpty()) {
            destinarExemplarNaFilaComponent.destinar(reservados.get(0), LocalDateTime.now());
        }
    }
}
