package erp.uniaura.services.web.atividadeComplementar.consultarMeuProgressoDeAtividadesComplementares.v1;

import cloudsupport.security.HasAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;

@Ws
@RequiredArgsConstructor
public class ConsultarMeuProgressoDeAtividadesComplementaresWsV1 extends BaseWs {

    private final ConsultarMeuProgressoDeAtividadesComplementaresServiceV1 consultarMeuProgressoDeAtividadesComplementaresServiceV1;

    // --- ENDPOINT DO ALUNO QUE CONSULTA QUANTO JÁ CUMPRIU DAS ATIVIDADES COMPLEMENTARES ---
    @GetMapping
    @HasAuthority("ROLE_ALUNO")
    @Operation(summary = "Consulta o progresso do aluno logado nas atividades complementares",
            description = "Devolve as horas exigidas, aprovadas, pendentes e faltantes, com o detalhe por categoria. "
                    + "Só as horas aprovadas contam. Erro 422 se o usuário não tiver cadastro de aluno.")
    public ConsultarMeuProgressoDeAtividadesComplementaresRetornoV1 consultar(@LoggedInUserId String usuarioUid) {
        return consultarMeuProgressoDeAtividadesComplementaresServiceV1.consultar(Long.valueOf(usuarioUid));
    }
}
