package erp.uniaura.services.web.ouvidoria.consultarManifestacaoPorProtocolo.v1;

import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class ConsultarManifestacaoPorProtocoloWsV1 extends BaseWs {

    private final ConsultarManifestacaoPorProtocoloServiceV1 consultarManifestacaoPorProtocoloServiceV1;

    // --- PÚBLICO, LIBERADO EM cloudsupport.security.allow-paths; É POST PARA O CPF NÃO FICAR NA URL ---
    @PostMapping
    @Operation(summary = "Consulta o andamento de uma manifestação pelo protocolo e CPF, sem login",
            description = "Devolve status, prazo e as respostas visíveis a quem registrou. "
                    + "Erro 422, com a mesma mensagem, se o protocolo não existir ou o CPF não for o de quem registrou.")
    public ConsultarManifestacaoPorProtocoloRetornoV1 consultar(@Valid @RequestBody ConsultarManifestacaoPorProtocoloParamsV1 params) {
        return consultarManifestacaoPorProtocoloServiceV1.consultar(params);
    }
}
