package erp.uniaura.services.web.atividadeComplementar.pesquisarMinhasAtividadesComplementares.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.AtividadeComplementar;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PesquisarMinhasAtividadesComplementaresServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;

    // --- LISTA SÓ AS ATIVIDADES DO ALUNO LOGADO, COM PAGINAÇÃO E FILTRO POR STATUS ---
    @Transactional(readOnly = true)
    public PesquisarMinhasAtividadesComplementaresRetornoV1 pesquisar(Long usuarioUid, PesquisarMinhasAtividadesComplementaresParamsV1 params) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);

        PageableQuery.Result<PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1> resultado =
                PageableQuery.<AtividadeComplementar, PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1>builder()
                        .clazz(AtividadeComplementar.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order(params.getOrdem())
                        .predicate((criteria, from) -> {
                            Predicate doAluno = cb().equal(from.get("aluno"), aluno);

                            if (params.getStatus() != null) {
                                criteria.where(doAluno, cb().equal(from.get("status"), params.getStatus()));
                            } else {
                                criteria.where(doAluno);
                            }
                        })
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        PesquisarMinhasAtividadesComplementaresRetornoV1 retorno = new PesquisarMinhasAtividadesComplementaresRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A ATIVIDADE NO ITEM DE RETORNO ---
    private PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1 paraRetorno(AtividadeComplementar atividade) {
        PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1 item = new PesquisarMinhasAtividadesComplementaresAtividadeRetornoV1();

        item.setUid(atividade.getUid());
        item.setDescricao(atividade.getDescricao());
        item.setCategoria(atividade.getCategoria());
        item.setHoras(atividade.getHoras());
        item.setStatus(atividade.getStatus());
        item.setMotivoRecusa(atividade.getMotivoRecusa());
        item.setCriadoEm(atividade.getCriadoEm());

        return item;
    }
}
