package erp.uniaura.services.web.contato.registrarMensagemDeContato.v1;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarMensagemDeContatoParamsV1 {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(min = 5, max = 150, message = "O nome deve ter entre 5 e 150 caracteres.")
    private String nome;

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;

    @Pattern(regexp = "^$|\\d{10,11}", message = "Informe o telefone com DDD, só números.")
    private String telefone;

    @NotBlank(message = "O assunto é obrigatório.")
    @Pattern(regexp = "MATRICULA|SECRETARIA|FINANCEIRO|COORDENACAO|BIBLIOTECA|OUVIDORIA|OUTROS", message = "Assunto inválido.")
    private String assunto;

    @NotBlank(message = "A mensagem é obrigatória.")
    @Size(min = 20, max = 5000, message = "A mensagem deve ter entre 20 e 5000 caracteres.")
    private String mensagem;
}
