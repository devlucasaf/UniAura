package erp.uniaura.services.web.academico.consultarMinhaGradeHoraria.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ConsultarMinhaGradeHorariaRetornoV1 {

    @Schema(description = "Aulas da semana, ordenadas por dia e horário de início")
    private List<ConsultarMinhaGradeHorariaAulaRetornoV1> aulas;
}
