package erp.uniaura.services.common.biblioteca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.infra.email.EmailService;
import erp.uniaura.persistence.entities.Emprestimo;
import erp.uniaura.persistence.entities.StatusEmprestimo;
import erp.uniaura.persistence.entities.TipoNotificacao;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.notificacao.CriarNotificacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AvisarEmprestimosPrestesAVencerComponent extends BaseComponent {

    private static final int DIAS_DE_ANTECEDENCIA = 2;

    private final EmailService emailService;
    private final CriarNotificacaoComponent criarNotificacaoComponent;

    // --- AVISA POR E-MAIL QUEM TEM EMPRÉSTIMO ATIVO COM A DEVOLUÇÃO PREVISTA PARA DAQUI A 2 DIAS ---
    @Transactional
    public int avisar() {
        LocalDate dia = LocalDate.now().plusDays(DIAS_DE_ANTECEDENCIA);

        List<Emprestimo> prestesAVencer = em()
                .createQuery("select e from Emprestimo e where e.status = :status and e.dataDevolucaoPrevista >= :inicio and e.dataDevolucaoPrevista < :fim", Emprestimo.class)
                .setParameter("status", StatusEmprestimo.ATIVO)
                .setParameter("inicio", dia.atStartOfDay())
                .setParameter("fim", dia.plusDays(1).atStartOfDay())
                .getResultList();

        for (Emprestimo emprestimo : prestesAVencer) {
            Usuario usuario = emprestimo.getUsuario();

            emailService.notificarEmprestimoPrestesAVencer(
                    usuario.getEmail(),
                    usuario.getNome(),
                    emprestimo.getExemplar().getLivro().getTitulo(),
                    emprestimo.getDataDevolucaoPrevista().toLocalDate()
            );

            criarNotificacaoComponent.criar(usuario, TipoNotificacao.BIBLIOTECA, "Devolução em breve",
                    "O livro \"" + emprestimo.getExemplar().getLivro().getTitulo() + "\" deve ser devolvido em "
                            + emprestimo.getDataDevolucaoPrevista().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".",
                    "/portal-do-aluno/biblioteca/meus-emprestimos");
        }

        return prestesAVencer.size();
    }
}
