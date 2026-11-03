package erp.uniaura.services.web.calendario.pesquisarMinhasInscricoes.v1;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PesquisarMinhasInscricoesInscricaoRetornoV1 {

    @Schema(description = "Identificador público do evento")
    private Long eventoUid;
    private String titulo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalDateTime inscritoEm;
}
