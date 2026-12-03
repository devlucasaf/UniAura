package erp.uniaura.infra.email;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@Profile({"local", "test"})
@ConditionalOnProperty(prefix = "app.email", name = "provider", havingValue = "log", matchIfMissing = true)
public class LogEmailService implements EmailService {

    // --- ENVIA SENHA TEMPORÁRIA ---
    @Override
    public void enviarSenhaTemporaria(String destinatario, String nome, String senhaTemporaria) {
        log.info("""

                Para: {} <{}>
                Assunto: Bem-vindo ao ERP Acadêmico - Acesso ao sistema

                Olá, {}!
                Sua conta foi criada. Use a senha temporária abaixo para o primeiro acesso
                e altere-a assim que possível:

                    Senha temporária: {}

                """, nome, destinatario, nome, senhaTemporaria
        );
    }

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCEU E ESTÁ EM ATRASO ---
    @Override
    public void notificarMensalidadeAtrasada(String destinatario, String nome, String competencia, BigDecimal valor) {
        log.info("""

                Para: {} <{}>
                Assunto: Mensalidade em atraso

                Olá, {}! A mensalidade de {} (R$ {}) está em atraso. Regularize para evitar a incidência de multa e juros.

                """, nome, destinatario, nome, competencia, valor
        );
    }

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO ESTÁ ATRASADO ---
    @Override
    public void notificarEmprestimoAtrasado(String destinatario, String nome, String livroTitulo, int diasAtraso) {
        log.info("""

                Para: {} <{}>
                Assunto: Empréstimo de livro atrasado

                Olá, {}! O livro "{}" está atrasado há {} dia(s). Devolva-o para evitar o acúmulo de multa.

                """, nome, destinatario, nome, livroTitulo, diasAtraso
        );
    }

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO VENCE EM POUCOS DIAS ---
    @Override
    public void notificarEmprestimoPrestesAVencer(String destinatario, String nome, String livroTitulo, LocalDate vencimento) {
        log.info("""

                Para: {} <{}>
                Assunto: Empréstimo de livro vence em breve

                Olá, {}! O livro "{}" deve ser devolvido até {}. Renove ou devolva para evitar multa.

                """, nome, destinatario, nome, livroTitulo, vencimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
    }

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCE EM POUCOS DIAS ---
    @Override
    public void notificarMensalidadeAVencer(String destinatario, String nome, String competencia, BigDecimal valor, LocalDate vencimento) {
        log.info("""

                Para: {} <{}>
                Assunto: Mensalidade vence em breve

                Olá, {}! A mensalidade de {} (R$ {}) vence em {}. Pague até a data para evitar multa e juros.

                """, nome, destinatario, nome, competencia, valor, vencimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
    }

    // --- AVISA QUEM ESTAVA NA FILA DE RESERVA QUE O LIVRO ESTÁ DISPONÍVEL PARA RETIRADA ---
    @Override
    public void notificarReservaDisponivel(String destinatario, String nome, String livroTitulo, LocalDateTime prazoRetirada) {
        log.info("""

                Para: {} <{}>
                Assunto: Livro reservado disponível para retirada

                Olá, {}! O livro "{}" que você reservou está disponível. Retire-o até {}, ou a reserva passa para o próximo da fila.

                """, nome, destinatario, nome, livroTitulo, prazoRetirada.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );
    }

    // --- ENVIA O CÓDIGO PARA REDEFINIR A SENHA ---
    @Override
    public void enviarCodigoDeRecuperacao(String destinatario, String nome, String codigo, int validadeMinutos) {
        log.info("""

                Para: {} <{}>
                Assunto: Código para redefinir a sua senha

                Olá, {}! Seu código para redefinir a senha é: {}
                Ele vale por {} minutos. Se não foi você, ignore este e-mail.

                """, nome, destinatario, nome, codigo, validadeMinutos
        );
    }

    // --- ENVIA O LINK DE CONFIRMAÇÃO DO CADASTRO ---
    @Override
    public void enviarConfirmacaoDeCadastro(String destinatario, String nome, String link, int validadeHoras) {
        log.info("""

                Para: {} <{}>
                Assunto: Confirme o seu cadastro na UniAura

                Olá, {}! Para ativar o seu acesso, confirme o cadastro neste link (vale por {} horas):
                {}
                Se não foi você, ignore este e-mail.

                """, nome, destinatario, nome, validadeHoras, link
        );
    }

    // --- AVISA O ALUNO QUE UMA NOTA FOI LANÇADA PARA ELE ---
    @Override
    public void notificarNotaLancada(String destinatario, String nome, String disciplina, BigDecimal valor) {
        log.info("""

                Para: {} <{}>
                Assunto: Nova nota lançada

                Olá, {}! Uma nova nota foi lançada em {}: {}.

                """, nome, destinatario, nome, disciplina, valor
        );
    }
}

