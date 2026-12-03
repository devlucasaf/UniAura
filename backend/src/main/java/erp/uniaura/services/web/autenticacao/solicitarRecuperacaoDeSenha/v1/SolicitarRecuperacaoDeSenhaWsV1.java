package erp.uniaura.services.web.autenticacao.solicitarRecuperacaoDeSenha.v1;

import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class SolicitarRecuperacaoDeSenhaWsV1 extends BaseWs {

    private final SolicitarRecuperacaoDeSenhaServiceV1 solicitarRecuperacaoDeSenhaServiceV1;

    // --- PÚBLICO (allow-paths): ENVIA POR E-MAIL O CÓDIGO DE RECUPERAÇÃO DE SENHA ---
    @PostMapping
    @Operation(summary = "Solicita o código de recuperação de senha",
            description = "Confere e-mail, CPF e data de nascimento e, se conferirem, envia por e-mail um código de 8 caracteres válido por 10 minutos. "
                    + "A resposta é sempre a mesma, conferindo ou não os dados, e o código nunca volta na resposta. "
                    + "Erro 429 se houver excesso de solicitações por IP ou por e-mail.")
    public SolicitarRecuperacaoDeSenhaRetornoV1 solicitar(@Valid @RequestBody SolicitarRecuperacaoDeSenhaParamsV1 params) {
        return solicitarRecuperacaoDeSenhaServiceV1.solicitar(params);
    }
}
