package erp.uniaura.services.web.arquivo.baixarArquivo.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaixarArquivoParamsV1 {

    @Schema(description = "Caminho do arquivo exatamente como veio na resposta da API (campo arquivoUrl, capaUrl ou comprovanteUrl)")
    @NotBlank(message = "O caminho do arquivo é obrigatório.")
    @Size(max = 500, message = "O caminho do arquivo deve ter no máximo 500 caracteres.")
    private String caminho;
}
