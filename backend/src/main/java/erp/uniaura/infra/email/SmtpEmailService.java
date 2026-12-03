package erp.uniaura.infra.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.email", name = "provider", havingValue = "smtp")
public class SmtpEmailService implements EmailService {

    private final JavaMailSender javaMailSender;

    // --- ENVIA SENHA TEMPORÁRIA ---
    @Override
    public void enviarSenhaTemporaria(String destinatario, String nome, String senhaTemporaria) {
        enviar(destinatario, "Bem-vindo ao ERP Acadêmico - Acesso ao sistema",
                "Olá, %s!\n\nSua conta foi criada. Use a senha temporária abaixo para o primeiro acesso e altere-a assim que possível:\n\nSenha temporária: %s"
                        .formatted(nome, senhaTemporaria)
        );
    }

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCEU E ESTÁ EM ATRASO ---
    @Override
    public void notificarMensalidadeAtrasada(String destinatario, String nome, String competencia, BigDecimal valor) {
        enviar(destinatario, "Mensalidade em atraso",
                "Olá, %s! A mensalidade de %s (R$ %s) está em atraso. Regularize para evitar a incidência de multa e juros."
                        .formatted(nome, competencia, valor)
        );
    }

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO ESTÁ ATRASADO ---
    @Override
    public void notificarEmprestimoAtrasado(String destinatario, String nome, String livroTitulo, int diasAtraso) {
        enviar(destinatario, "Empréstimo de livro atrasado",
                "Olá, %s! O livro \"%s\" está atrasado há %d dia(s). Devolva-o para evitar o acúmulo de multa."
                        .formatted(nome, livroTitulo, diasAtraso));
    }

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO VENCE EM POUCOS DIAS ---
    @Override
    public void notificarEmprestimoPrestesAVencer(String destinatario, String nome, String livroTitulo, LocalDate vencimento) {
        enviar(destinatario, "Empréstimo de livro vence em breve",
                "Olá, %s! O livro \"%s\" deve ser devolvido até %s. Renove ou devolva para evitar multa."
                        .formatted(nome, livroTitulo, vencimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
    }

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCE EM POUCOS DIAS ---
    @Override
    public void notificarMensalidadeAVencer(String destinatario, String nome, String competencia, BigDecimal valor, LocalDate vencimento) {
        enviar(destinatario, "Mensalidade vence em breve",
                "Olá, %s! A mensalidade de %s (R$ %s) vence em %s. Pague até a data para evitar multa e juros."
                        .formatted(nome, competencia, valor, vencimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
        );
    }

    // --- AVISA QUEM ESTAVA NA FILA DE RESERVA QUE O LIVRO ESTÁ DISPONÍVEL PARA RETIRADA ---
    @Override
    public void notificarReservaDisponivel(String destinatario, String nome, String livroTitulo, LocalDateTime prazoRetirada) {
        enviar(destinatario, "Livro reservado disponível para retirada",
                "Olá, %s! O livro \"%s\" que você reservou está disponível. Retire-o até %s, ou a reserva passa para o próximo da fila."
                        .formatted(nome, livroTitulo, prazoRetirada.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
        );
    }

    // --- ENVIA O CÓDIGO PARA REDEFINIR A SENHA ---
    @Override
    public void enviarCodigoDeRecuperacao(String destinatario, String nome, String codigo, int validadeMinutos) {
        enviar(destinatario, "Código para redefinir a sua senha",
                "Olá, %s! Seu código para redefinir a senha é: %s. Ele vale por %d minutos. Se não foi você, ignore este e-mail."
                        .formatted(nome, codigo, validadeMinutos)
        );
    }

    // --- ENVIA O LINK DE CONFIRMAÇÃO DO CADASTRO ---
    @Override
    public void enviarConfirmacaoDeCadastro(String destinatario, String nome, String link, int validadeHoras) {
        enviar(destinatario, "Confirme o seu cadastro na UniAura",
                "Olá, %s! Para ativar o seu acesso, confirme o cadastro neste link (vale por %d horas): %s Se não foi você, ignore este e-mail."
                        .formatted(nome, validadeHoras, link)
        );
    }

    // --- AVISA O ALUNO QUE UMA NOTA FOI LANÇADA PARA ELE ---
    @Override
    public void notificarNotaLancada(String destinatario, String nome, String disciplina, BigDecimal valor) {
        enviar(destinatario, "Nova nota lançada",
                "Olá, %s! Uma nova nota foi lançada em %s: %s.".formatted(nome, disciplina, valor)
        );
    }

    // --- MONTA E ENVIA O E-MAIL, REGISTRANDO FALHA SEM INTERROMPER O FLUXO CHAMADOR ---
    private void enviar(String destinatario, String assunto, String corpo) {
        try {
            SimpleMailMessage mensagem = new SimpleMailMessage();
            mensagem.setTo(destinatario);
            mensagem.setSubject(assunto);
            mensagem.setText(corpo);
            javaMailSender.send(mensagem);
        } catch (Exception ex) {
            log.error("Falha ao enviar e-mail para {}: {}", destinatario, ex.getMessage());
        }
    }
}
