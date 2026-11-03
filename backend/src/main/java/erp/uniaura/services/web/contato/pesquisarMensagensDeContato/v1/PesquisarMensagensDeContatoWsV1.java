package erp.uniaura.services.web.contato.pesquisarMensagensDeContato.v1;

import cloudsupport.security.HasAnyAuthority;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class PesquisarMensagensDeContatoWsV1 extends BaseWs {

    private final PesquisarMensagensDeContatoServiceV1 pesquisarMensagensDeContatoServiceV1;

    // --- ENDPOINT DA EQUIPE QUE LISTA AS MENSAGENS RECEBIDAS PELO FALE CONOSCO ---
    @GetMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_SECRETARIA'"})
    @Operation(summary = "Pesquisa as mensagens do Fale conosco de forma paginada",
            description = "Filtros opcionais por situação (respondida) e assunto. Para ver só as pendentes, use respondida=false.")
    public PesquisarMensagensDeContatoRetornoV1 pesquisar(@Valid @ParameterObject PesquisarMensagensDeContatoParamsV1 params) {
        return pesquisarMensagensDeContatoServiceV1.pesquisar(params);
    }
}
