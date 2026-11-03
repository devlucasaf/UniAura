package erp.uniaura.services.web.atividadeComplementar.pesquisarAtividadesComplementares.v1;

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
public class PesquisarAtividadesComplementaresWsV1 extends BaseWs {

    private final PesquisarAtividadesComplementaresServiceV1 pesquisarAtividadesComplementaresServiceV1;

    // --- ENDPOINT DA COORDENAÇÃO QUE LISTA AS ATIVIDADES COMPLEMENTARES DE TODOS OS ALUNOS ---
    @GetMapping
    @HasAnyAuthority({"'ROLE_ADMIN'", "'ROLE_COORDENADOR'"})
    @Operation(summary = "Pesquisa as atividades complementares de todos os alunos de forma paginada",
            description = "Usada pela coordenação para analisar as atividades. Filtro opcional por status; para ver só as pendentes, use status=PENDENTE.")
    public PesquisarAtividadesComplementaresRetornoV1 pesquisar(@Valid @ParameterObject PesquisarAtividadesComplementaresParamsV1 params) {
        return pesquisarAtividadesComplementaresServiceV1.pesquisar(params);
    }
}
