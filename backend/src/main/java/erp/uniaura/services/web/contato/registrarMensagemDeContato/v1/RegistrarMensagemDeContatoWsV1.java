package erp.uniaura.services.web.contato.registrarMensagemDeContato.v1;

import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class RegistrarMensagemDeContatoWsV1 extends BaseWs {

    private final RegistrarMensagemDeContatoServiceV1 registrarMensagemDeContatoServiceV1;

    // --- ENDPOINT PÚBLICO DO FALE CONOSCO ---
    @PostMapping
    @Operation(summary = "Registra uma mensagem do Fale conosco, sem login",
            description = "Recebe nome, e-mail, telefone (opcional), assunto e mensagem. Erro 422 se algum dado for inválido.")
    public void registrar(@Valid @RequestBody RegistrarMensagemDeContatoParamsV1 params) {
        registrarMensagemDeContatoServiceV1.registrar(params);
    }
}
