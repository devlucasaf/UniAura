package erp.uniaura.services.web.biblioteca.cancelarReserva.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Reserva;
import erp.uniaura.persistence.entities.StatusReserva;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.biblioteca.BuscarReservaComponent;
import erp.uniaura.services.common.biblioteca.ReordenarFilaDeReservasComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.services.common.biblioteca.DestinarExemplarNaFilaComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CancelarReservaServiceV1 extends BaseService {

    private final DestinarExemplarNaFilaComponent destinarExemplarNaFilaComponent;
    private final BuscarReservaComponent buscarReservaComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final ReordenarFilaDeReservasComponent reordenarFilaDeReservasComponent;

    // --- CANCELA A RESERVA E REORDENA A FILA DE RESERVAS DO LIVRO ---
    @Transactional
    public void cancelar(Long usuarioUid, CancelarReservaParamsV1 params) {
        Reserva reserva = buscarReservaComponent.buscarPorUid(params.getUid());
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        boolean equipe = autenticado.getRole() == TipoUsuario.BIBLIOTECARIO || autenticado.getRole() == TipoUsuario.ADMIN;

        if (!equipe && !reserva.getUsuario().getId().equals(autenticado.getId())) {
            throw new BusinessException("Você não pode cancelar reservas de outro usuário.");
        }

        // --- SÓ RESERVA QUE AINDA AGUARDA PODE SER CANCELADA; ATENDIDA, EXPIRADA E JÁ CANCELADA FICAM COMO ESTÃO ---
        if (reserva.getStatus() != StatusReserva.AGUARDANDO) {
            throw new BusinessException("Só é possível cancelar uma reserva que ainda aguarda a retirada.");
        }

        // --- QUEM JÁ TINHA UM EXEMPLAR RESERVADO (prazoRetirada PREENCHIDO) PERDE ELE, E O EXEMPLAR NÃO PODE FICAR PARADO RESERVADO PARA NINGUÉM ---
        boolean tinhaExemplarReservado = reserva.getPrazoRetirada() != null;

        reserva.setStatus(StatusReserva.CANCELADA);
        reserva.merge();

        reordenarFilaDeReservasComponent.reordenar(reserva.getLivro());

        if (tinhaExemplarReservado) {
            repassarOuLiberarExemplar(reserva);
        }
    }

    // --- O EXEMPLAR QUE ESTAVA RESERVADO PARA A RESERVA CANCELADA VAI PARA O PRÓXIMO DA FILA OU FICA DISPONÍVEL ---
    private void repassarOuLiberarExemplar(Reserva reserva) {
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
