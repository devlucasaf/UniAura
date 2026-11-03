package erp.uniaura.services.web.ouvidoria.registrarManifestacaoPublica.v1;

import erp.uniaura.persistence.entities.TipoManifestacao;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.br.CPF;

@Getter
@Setter
public class RegistrarManifestacaoPublicaParamsV1 {

    @Schema(description = "Nome de quem se manifesta")
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    private String nome;

    @Schema(description = "CPF, só números ou com pontuação")
    @NotBlank(message = "O CPF é obrigatório.")
    @CPF(message = "Informe um CPF válido.")
    private String cpf;

    @Schema(description = "E-mail para receber a resposta")
    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;

    @Schema(description = "Telefone com DDD, só números (10 ou 11 dígitos)")
    @NotBlank(message = "O telefone é obrigatório.")
    @Pattern(regexp = "\\d{10,11}", message = "Informe o telefone com DDD, só números (10 ou 11 dígitos).")
    private String telefone;

    @Schema(description = "Tipo da manifestação: elogio, sugestão, reclamação, solicitação ou denúncia")
    @NotNull(message = "O tipo da manifestação é obrigatório.")
    private TipoManifestacao tipo;

    @Schema(description = "Mensagem, de 10 a 20000 caracteres")
    @NotBlank(message = "A mensagem é obrigatória.")
    @Size(min = 10, max = 20000, message = "A mensagem deve ter entre 10 e 20000 caracteres.")
    private String mensagem;
}
