package erp.uniaura.services.web.notificacao.pesquisarMinhasNotificacoes.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Notificacao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PesquisarMinhasNotificacoesServiceV1 extends BaseService {

    // --- LISTA AS NOTIFICAÇÕES DO USUÁRIO LOGADO, DA MAIS RECENTE PARA A MAIS ANTIGA ---
    @Transactional(readOnly = true)
    public PesquisarMinhasNotificacoesRetornoV1 pesquisar(Long usuarioUid, PesquisarMinhasNotificacoesParamsV1 params) {
        PageableQuery.Result<PesquisarMinhasNotificacoesNotificacaoRetornoV1> resultado =
                PageableQuery.<Notificacao, PesquisarMinhasNotificacoesNotificacaoRetornoV1>builder()
                        .clazz(Notificacao.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order("-criadoEm")
                        .predicate((criteria, from) -> {
                            if (Boolean.TRUE.equals(params.getSomenteNaoLidas())) {
                                criteria.where(
                                        cb().equal(from.get("usuario").get("uid"), usuarioUid),
                                        cb().isNull(from.get("lidaEm")));
                            } else {
                                criteria.where(cb().equal(from.get("usuario").get("uid"), usuarioUid));
                            }
                        })
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        Long naoLidas = em()
                .createQuery("select count(n) from Notificacao n where n.usuario.uid = :usuarioUid and n.lidaEm is null", Long.class)
                .setParameter("usuarioUid", usuarioUid)
                .getSingleResult();

        PesquisarMinhasNotificacoesRetornoV1 retorno = new PesquisarMinhasNotificacoesRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setNaoLidas(naoLidas);
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A NOTIFICAÇÃO NO ITEM DE RETORNO ---
    private PesquisarMinhasNotificacoesNotificacaoRetornoV1 paraRetorno(Notificacao notificacao) {
        PesquisarMinhasNotificacoesNotificacaoRetornoV1 item = new PesquisarMinhasNotificacoesNotificacaoRetornoV1();

        item.setUid(notificacao.getUid());
        item.setTipo(notificacao.getTipo());
        item.setTitulo(notificacao.getTitulo());
        item.setTexto(notificacao.getTexto());
        item.setLink(notificacao.getLink());
        item.setLida(notificacao.getLidaEm() != null);
        item.setCriadoEm(notificacao.getCriadoEm());

        return item;
    }
}
