package erp.uniaura.services.web.calendario.pesquisarMinhasInscricoes.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.InscricaoEvento;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PesquisarMinhasInscricoesServiceV1 extends BaseService {

    // --- LISTA AS INSCRIÇÕES DO USUÁRIO LOGADO ---
    @Transactional(readOnly = true)
    public PesquisarMinhasInscricoesRetornoV1 pesquisar(Long usuarioUid) {
        List<InscricaoEvento> inscricoes = em()
                .createQuery("select i from InscricaoEvento i join fetch i.evento e where i.usuario.uid = :usuarioUid order by e.dataInicio", InscricaoEvento.class)
                .setParameter("usuarioUid", usuarioUid)
                .getResultList();

        List<PesquisarMinhasInscricoesInscricaoRetornoV1> lista = new ArrayList<>();

        for (InscricaoEvento inscricao : inscricoes) {
            PesquisarMinhasInscricoesInscricaoRetornoV1 item = new PesquisarMinhasInscricoesInscricaoRetornoV1();

            item.setEventoUid(inscricao.getEvento().getUid());
            item.setTitulo(inscricao.getEvento().getTitulo());
            item.setDataInicio(inscricao.getEvento().getDataInicio());
            item.setDataFim(inscricao.getEvento().getDataFim());
            item.setInscritoEm(inscricao.getCriadoEm());
            lista.add(item);
        }

        PesquisarMinhasInscricoesRetornoV1 retorno = new PesquisarMinhasInscricoesRetornoV1();

        retorno.setLista(lista);

        return retorno;
    }
}
