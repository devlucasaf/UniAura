package erp.uniaura.services.web.academico.consultarMeuHistoricoEscolar.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ConsultarMeuHistoricoEscolarRetornoV1 {

    private String                                                  alunoNome;
    private String                                                  matriculaRA;
    private String                                                  curso;

    @Schema(description = "Média ponderada de todas as notas lançadas; nula se ainda não há nota")
    private BigDecimal                                              mediaGeral;

    @Schema(description = "Disciplinas das turmas do aluno e as que já têm nota lançada")
    private List<ConsultarMeuHistoricoEscolarDisciplinaRetornoV1>   disciplinas;
}
