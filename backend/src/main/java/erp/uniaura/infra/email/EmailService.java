package erp.uniaura.infra.email;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface EmailService {

    // --- ENVIA A SENHA TEMPORÁRIA GERADA PARA UM NOVO USUÁRIO ---
    void enviarSenhaTemporaria(String destinatario, String nome, String senhaTemporaria);

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCEU E ESTÁ EM ATRASO ---
    void notificarMensalidadeAtrasada(String destinatario, String nome, String competencia, BigDecimal valor);

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO ESTÁ ATRASADO ---
    void notificarEmprestimoAtrasado(String destinatario, String nome, String livroTitulo, int diasAtraso);

    // --- AVISA O USUÁRIO QUE UM EMPRÉSTIMO DE LIVRO VENCE EM POUCOS DIAS ---
    void notificarEmprestimoPrestesAVencer(String destinatario, String nome, String livroTitulo, LocalDate vencimento);

    // --- AVISA O ALUNO QUE UMA MENSALIDADE VENCE EM POUCOS DIAS ---
    void notificarMensalidadeAVencer(String destinatario, String nome, String competencia, BigDecimal valor, LocalDate vencimento);

    // --- AVISA QUEM ESTAVA NA FILA DE RESERVA QUE O LIVRO ESTÁ DISPONÍVEL PARA RETIRADA ---
    void notificarReservaDisponivel(String destinatario, String nome, String livroTitulo, LocalDateTime prazoRetirada);

    // --- ENVIA O CÓDIGO PARA REDEFINIR A SENHA ---
    void enviarCodigoDeRecuperacao(String destinatario, String nome, String codigo, int validadeMinutos);

    // --- ENVIA O LINK PARA CONFIRMAR O CADASTRO FEITO PELO SITE; SÓ DEPOIS DELE O ACESSO É ATIVADO ---
    void enviarConfirmacaoDeCadastro(String destinatario, String nome, String link, int validadeHoras);

    // --- AVISA O ALUNO QUE UMA NOTA FOI LANÇADA PARA ELE ---
    void notificarNotaLancada(String destinatario, String nome, String disciplina, BigDecimal valor);
}
