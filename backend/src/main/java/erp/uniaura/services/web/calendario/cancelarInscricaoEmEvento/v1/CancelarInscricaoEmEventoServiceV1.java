package erp.uniaura.services.web.calendario.cancelarInscricaoEmEvento.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.EventoAcademico;
import erp.uniaura.persistence.entities.InscricaoEvento;
import erp.uniaura.services.common.calendario.BuscarEventoAcademicoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CancelarInscricaoEmEventoServiceV1 extends BaseService {

    private final BuscarEventoAcademicoComponent buscarEventoAcademicoComponent;

    // --- REMOVE A INSCRIÇÃO DO USUÁRIO NO EVENTO ---
    @Transactional
    public void cancelar(Long usuarioUid, CancelarInscricaoEmEventoParamsV1 params) {
        EventoAcademico evento = buscarEventoAcademicoComponent.buscarPorUid(params.getEventoUid());

        List<InscricaoEvento> inscricoes = em()
                .createQuery("select i from InscricaoEvento i where i.evento = :evento and i.usuario.uid = :usuarioUid", InscricaoEvento.class)
                .setParameter("evento", evento)
                .setParameter("usuarioUid", usuarioUid)
                .getResultList();

        if (inscricoes.isEmpty()) {
            throw new BusinessException("Você não está inscrito neste evento.");
        }

        inscricoes.get(0).remove();
    }
}
