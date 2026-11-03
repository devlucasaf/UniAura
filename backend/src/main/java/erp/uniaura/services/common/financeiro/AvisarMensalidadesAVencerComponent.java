package erp.uniaura.services.common.financeiro;

import cloudsupport.services.BaseComponent;

import erp.uniaura.infra.email.EmailService;
import erp.uniaura.persistence.entities.Mensalidade;
import erp.uniaura.persistence.entities.StatusMensalidade;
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
public class AvisarMensalidadesAVencerComponent extends BaseComponent {

    private static final int DIAS_DE_ANTECEDENCIA = 3;

    private final EmailService emailService;
    private final CriarNotificacaoComponent criarNotificacaoComponent;

    // --- AVISA POR E-MAIL O ALUNO COM MENSALIDADE PENDENTE QUE VENCE DAQUI A 3 DIAS; ---
    @Transactional
    public int avisar() {
        List<Mensalidade> aVencer = em()
                .createQuery("select m from Mensalidade m where m.status = :status and m.vencimento = :vencimento", Mensalidade.class)
                .setParameter("status", StatusMensalidade.PENDENTE)
                .setParameter("vencimento", LocalDate.now().plusDays(DIAS_DE_ANTECEDENCIA))
                .getResultList();

        for (Mensalidade mensalidade : aVencer) {
            Usuario usuario = mensalidade.getAluno().getUsuario();

            if (usuario != null) {
                emailService.notificarMensalidadeAVencer(usuario.getEmail(), usuario.getNome(),
                        mensalidade.getCompetencia(), mensalidade.getValor(), mensalidade.getVencimento());
                criarNotificacaoComponent.criar(usuario, TipoNotificacao.FINANCEIRO, "Mensalidade vence em breve",
                        "A mensalidade de " + mensalidade.getCompetencia() + " vence em " + mensalidade.getVencimento().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".", null);
            }
        }

        return aVencer.size();
    }
}
