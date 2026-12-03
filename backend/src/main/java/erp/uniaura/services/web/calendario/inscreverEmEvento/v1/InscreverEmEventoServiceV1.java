package erp.uniaura.services.web.calendario.inscreverEmEvento.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.EventoAcademico;
import erp.uniaura.persistence.entities.InscricaoEvento;
import erp.uniaura.persistence.entities.TipoEvento;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.calendario.BuscarEventoAcademicoComponent;
import erp.uniaura.services.common.calendario.ContarInscritosDoEventoComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InscreverEmEventoServiceV1 extends BaseService {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;

    private final BuscarEventoAcademicoComponent buscarEventoAcademicoComponent;
    private final ContarInscritosDoEventoComponent contarInscritosDoEventoComponent;

    // --- INSCREVE O USUÁRIO NO EVENTO, RESPEITANDO O TIPO, A DATA, A DUPLICIDADE E O LIMITE DE VAGAS ---
    @Transactional
    public void inscrever(Long usuarioUid, InscreverEmEventoParamsV1 params) {
        // --- AS VAGAS SÃO CONTADAS POR EVENTO; SEM O LOCK, DUAS INSCRIÇÕES NA ÚLTIMA VAGA PASSAM AS DUAS ---
        obterLockExclusivoComponent.obter("uniaura:evento:" + params.getEventoUid());

        EventoAcademico evento = buscarEventoAcademicoComponent.buscarPorUid(params.getEventoUid());

        if (evento.getTipo() != TipoEvento.EVENTO) {
            throw new BusinessException("Só é possível se inscrever em eventos.");
        }

        LocalDate ultimoDia = evento.getDataFim();

        if (ultimoDia == null) {
            ultimoDia = evento.getDataInicio();
        }

        if (ultimoDia.isBefore(LocalDate.now())) {
            throw new BusinessException("Este evento já aconteceu.");
        }

        Long jaInscrito = em()
                .createQuery("select count(i) from InscricaoEvento i where i.evento = :evento and i.usuario.uid = :usuarioUid", Long.class)
                .setParameter("evento", evento)
                .setParameter("usuarioUid", usuarioUid)
                .getSingleResult();

        if (jaInscrito > 0) {
            throw new BusinessException("Você já está inscrito neste evento.");
        }

        if (evento.getVagas() != null && contarInscritosDoEventoComponent.contar(evento) >= evento.getVagas()) {
            throw new BusinessException("As vagas deste evento acabaram.");
        }

        InscricaoEvento inscricao = new InscricaoEvento();

        inscricao.setEvento(evento);
        inscricao.setUsuario(buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid));
        inscricao.persist();
    }
}
