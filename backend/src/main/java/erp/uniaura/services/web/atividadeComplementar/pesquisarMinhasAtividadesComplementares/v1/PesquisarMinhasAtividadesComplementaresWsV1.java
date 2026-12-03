package erp.uniaura.services.web.atividadeComplementar.pesquisarMinhasAtividadesComplementares.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class PesquisarMinhasAtividadesComplementaresWsV1 extends BaseWs {

    private final PesquisarMinhasAtividadesComplementaresServiceV1 pesquisarMinhasAtividadesComplementaresServiceV1;

    // --- ENDPOINT DO ALUNO QUE LISTA AS PRÓPRIAS ATIVIDADES COMPLEMENTARES ---
    @GetMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Pesquisa as atividades complementares do aluno logado de forma paginada",
            description = "Devolve só as atividades do aluno identificado pelo token, com filtro opcional por status. "
                    + "Erro 422 se o usuário não tiver cadastro de aluno.")
    public PesquisarMinhasAtividadesComplementaresRetornoV1 pesquisar(@LoggedInUserId String usuarioUid, @Valid @ParameterObject PesquisarMinhasAtividadesComplementaresParamsV1 params) {
        return pesquisarMinhasAtividadesComplementaresServiceV1.pesquisar(Long.valueOf(usuarioUid), params);
    }
}
