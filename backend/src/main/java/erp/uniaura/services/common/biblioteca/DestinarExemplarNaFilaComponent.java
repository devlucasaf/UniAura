package erp.uniaura.services.common.biblioteca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.infra.email.EmailService;
import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.Livro;
import erp.uniaura.persistence.entities.Reserva;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusReserva;
import erp.uniaura.persistence.entities.TipoNotificacao;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.notificacao.CriarNotificacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

// --- A ÚNICA REGRA DE "O EXEMPLAR FICOU LIVRE: PARA QUEM ELE VAI?" (DEVOLUÇÃO, RESERVA EXPIRADA E RESERVA CANCELADA) ---
// Antes, três lugares repetiam esta regra e cada um escolhia "o primeiro da fila" sem ver se ele JÁ tinha um exemplar à espera: com dois
// exemplares devolvidos, o primeiro da fila ficava com os dois e o segundo, que também esperava, não recebia nenhum.
@Component
@RequiredArgsConstructor
public class DestinarExemplarNaFilaComponent extends BaseComponent {

    // --- DIAS QUE QUEM RECEBEU O EXEMPLAR RESERVADO TEM PARA RETIRÁ-LO ---
    public static final int PRAZO_DE_RETIRADA_DA_RESERVA_EM_DIAS = 2;

    private final EmailService emailService;
    private final CriarNotificacaoComponent criarNotificacaoComponent;

    // --- O EXEMPLAR LIVRE VAI PARA O PRIMEIRO DA FILA QUE AINDA NÃO TEM EXEMPLAR À ESPERA (prazoRetirada VAZIO); SEM NINGUÉM ASSIM, FICA DISPONÍVEL ---
    public void destinar(Exemplar exemplar, LocalDateTime agora) {
        List<Reserva> semExemplar = em()
                .createQuery("select r from Reserva r where r.livro = :livro and r.status = :status and r.prazoRetirada is null order by r.posicaoFila", Reserva.class)
                .setParameter("livro", exemplar.getLivro())
                .setParameter("status", StatusReserva.AGUARDANDO)
                .setMaxResults(1)
                .getResultList();

        if (semExemplar.isEmpty()) {
            exemplar.setStatus(StatusExemplar.DISPONIVEL);
            exemplar.merge();

            return;
        }

        Reserva proxima = semExemplar.get(0);

        proxima.setPrazoRetirada(agora.plusDays(PRAZO_DE_RETIRADA_DA_RESERVA_EM_DIAS));
        proxima.merge();

        exemplar.setStatus(StatusExemplar.RESERVADO);
        exemplar.merge();

        avisar(proxima, exemplar.getLivro());
    }

    private void avisar(Reserva reserva, Livro livro) {
        Usuario usuario = reserva.getUsuario();

        emailService.notificarReservaDisponivel(usuario.getEmail(), usuario.getNome(), livro.getTitulo(), reserva.getPrazoRetirada());
        criarNotificacaoComponent.criar(usuario, TipoNotificacao.BIBLIOTECA, "Livro reservado disponível",
                "O livro \"" + livro.getTitulo() + "\" está disponível para retirada.", "/portal-do-aluno/biblioteca/minhas-reservas");
    }
}
