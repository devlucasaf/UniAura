package erp.uniaura.services.web.contato.pesquisarMensagensDeContato.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.MensagemContato;

import jakarta.persistence.criteria.Predicate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PesquisarMensagensDeContatoServiceV1 extends BaseService {

    private static final int TAMANHO_DO_RESUMO = 120;

    // --- LISTA AS MENSAGENS DO FALE CONOSCO, COM FILTRO POR SITUAÇÃO E ASSUNTO ---
    @Transactional(readOnly = true)
    public PesquisarMensagensDeContatoRetornoV1 pesquisar(PesquisarMensagensDeContatoParamsV1 params) {
        PageableQuery.Result<PesquisarMensagensDeContatoMensagemRetornoV1> resultado =
                PageableQuery.<MensagemContato, PesquisarMensagensDeContatoMensagemRetornoV1>builder()
                        .clazz(MensagemContato.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order(params.getOrdem())
                        .predicate((criteria, from) -> {
                            List<Predicate> filtros = new ArrayList<>();

                            if (Boolean.TRUE.equals(params.getRespondida())) {
                                filtros.add(cb().isNotNull(from.get("respondidaEm")));
                            }

                            if (Boolean.FALSE.equals(params.getRespondida())) {
                                filtros.add(cb().isNull(from.get("respondidaEm")));
                            }

                            if (params.getAssunto() != null) {
                                filtros.add(cb().equal(from.get("assunto"), params.getAssunto()));
                            }

                            if (!filtros.isEmpty()) {
                                criteria.where(filtros.toArray(new Predicate[0]));
                            }
                        })
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        PesquisarMensagensDeContatoRetornoV1 retorno = new PesquisarMensagensDeContatoRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A MENSAGEM NO ITEM DA LISTA, COM O TEXTO RESUMIDO ---
    private PesquisarMensagensDeContatoMensagemRetornoV1 paraRetorno(MensagemContato mensagem) {
        PesquisarMensagensDeContatoMensagemRetornoV1 item = new PesquisarMensagensDeContatoMensagemRetornoV1();

        String texto = mensagem.getMensagem();

        if (texto.length() > TAMANHO_DO_RESUMO) {
            texto = texto.substring(0, TAMANHO_DO_RESUMO).trim() + "...";
        }

        item.setUid(mensagem.getUid());
        item.setNome(mensagem.getNome());
        item.setEmail(mensagem.getEmail());
        item.setTelefone(mensagem.getTelefone());
        item.setAssunto(mensagem.getAssunto());
        item.setResumo(texto);
        item.setCriadoEm(mensagem.getCriadoEm());
        item.setRespondidaEm(mensagem.getRespondidaEm());

        return item;
    }
}
