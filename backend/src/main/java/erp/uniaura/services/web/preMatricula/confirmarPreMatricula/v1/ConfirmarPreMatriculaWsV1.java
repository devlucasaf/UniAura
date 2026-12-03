package erp.uniaura.services.web.preMatricula.confirmarPreMatricula.v1;

import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class ConfirmarPreMatriculaWsV1 extends BaseWs {

    private final ConfirmarPreMatriculaServiceV1 confirmarPreMatriculaServiceV1;

    // --- PÚBLICO (allow-paths): QUEM CLICA NO LINK DO E-MAIL AINDA NÃO TEM ACESSO ---
    @PostMapping
    @Operation(summary = "Confirma a pré-matrícula pelo link enviado ao e-mail pessoal e ativa o acesso",
            description = "O link vale por 48 horas e só pode ser usado uma vez. Devolve o nome, o e-mail institucional e o RA. "
                    + "Erro 422, sempre com a mesma mensagem, se o link for inválido, expirado ou já usado; 429 se houver excesso de tentativas.")
    public ConfirmarPreMatriculaRetornoV1 confirmar(@Valid @RequestBody ConfirmarPreMatriculaParamsV1 params) {
        return confirmarPreMatriculaServiceV1.confirmar(params);
    }
}
