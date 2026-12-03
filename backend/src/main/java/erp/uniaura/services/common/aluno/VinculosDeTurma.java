package erp.uniaura.services.common.aluno;

import erp.uniaura.persistence.entities.StatusMatricula;

import java.util.List;

public final class VinculosDeTurma {

    public static final List<StatusMatricula> STATUS_COM_VINCULO = List.of(StatusMatricula.ATIVA, StatusMatricula.CONCLUIDA);

    private VinculosDeTurma() {
    }
}
