package erp.uniaura.services.web.ouvidoria.registrarManifestacaoPublica.v1;

import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class RegistrarManifestacaoPublicaWsV1 extends BaseWs {

    private final RegistrarManifestacaoPublicaServiceV1 registrarManifestacaoPublicaServiceV1;

    // --- ENDPOINT PÚBLICO QUE REGISTRA UMA MANIFESTAÇÃO SEM LOGIN ---
    @PostMapping
    @Operation(summary = "Registra uma manifestação da ouvidoria pelo site, sem login",
            description = "Recebe nome, CPF, e-mail, telefone, tipo (elogio, sugestão, reclamação, solicitação ou denúncia) e a mensagem, de até 20000 caracteres. "
                    + "Cria a manifestação com status ABERTA e devolve o número de protocolo. Erro 422 se algum dado for inválido ou se não for possível gerarProtocolo um protocolo único.")
    public RegistrarManifestacaoPublicaRetornoV1 registrar(@Valid @RequestBody RegistrarManifestacaoPublicaParamsV1 params) {
        return registrarManifestacaoPublicaServiceV1.registrar(params);
    }
}
