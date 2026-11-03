package erp.uniaura.services.web.atividadeComplementar.pesquisarAtividadesComplementares.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.AtividadeComplementar;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PesquisarAtividadesComplementaresServiceV1 extends BaseService {

    // --- LISTA AS ATIVIDADES DE TODOS OS ALUNOS PARA A COORDENAÇÃO ANALISAR, COM FILTRO POR STATUS ---
    @Transactional(readOnly = true)
    public PesquisarAtividadesComplementaresRetornoV1 pesquisar(PesquisarAtividadesComplementaresParamsV1 params) {
        PageableQuery.Result<PesquisarAtividadesComplementaresAtividadeRetornoV1> resultado =
                PageableQuery.<AtividadeComplementar, PesquisarAtividadesComplementaresAtividadeRetornoV1>builder()
                        .clazz(AtividadeComplementar.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order(params.getOrdem())
                        .predicate((criteria, from) -> {
                            if (params.getStatus() != null) {
                                criteria.where(cb().equal(from.get("status"), params.getStatus()));
                            }
                        })
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        PesquisarAtividadesComplementaresRetornoV1 retorno = new PesquisarAtividadesComplementaresRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A ATIVIDADE NO ITEM DE RETORNO, COM OS DADOS DO ALUNO ---
    private PesquisarAtividadesComplementaresAtividadeRetornoV1 paraRetorno(AtividadeComplementar atividade) {
        PesquisarAtividadesComplementaresAtividadeRetornoV1 item = new PesquisarAtividadesComplementaresAtividadeRetornoV1();

        item.setUid(atividade.getUid());
        item.setAlunoUid(atividade.getAluno().getUid());
        item.setAlunoNome(atividade.getAluno().getUsuario().getNome());
        item.setAlunoMatriculaRA(atividade.getAluno().getMatriculaRA());
        item.setDescricao(atividade.getDescricao());
        item.setCategoria(atividade.getCategoria());
        item.setHoras(atividade.getHoras());
        item.setStatus(atividade.getStatus());
        item.setMotivoRecusa(atividade.getMotivoRecusa());
        item.setCriadoEm(atividade.getCriadoEm());

        return item;
    }
}
