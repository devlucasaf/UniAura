package erp.uniaura.services.web.atividadeComplementar.consultarMeuProgressoDeAtividadesComplementares.v1;

import erp.uniaura.persistence.entities.CategoriaAtividadeComplementar;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConsultarMeuProgressoDeAtividadesComplementaresCategoriaRetornoV1 {

    private CategoriaAtividadeComplementar  categoria;
    private Integer                         horasAprovadas;
    private Integer                         horasPendentes;
}
