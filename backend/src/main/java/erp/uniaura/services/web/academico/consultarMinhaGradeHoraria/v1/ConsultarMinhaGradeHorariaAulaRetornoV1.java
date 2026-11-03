package erp.uniaura.services.web.academico.consultarMinhaGradeHoraria.v1;

import erp.uniaura.persistence.entities.DiaSemana;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class ConsultarMinhaGradeHorariaAulaRetornoV1 {

    private DiaSemana   diaSemana;
    private LocalTime   horarioInicio;
    private LocalTime   horarioFim;
    private String      disciplinaNome;
    private String      professorNome;
    private String      turmaCodigo;
    private String      sala;
}
