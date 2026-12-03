package erp.uniaura.services.web.tcc.pesquisarMembrosDaBanca.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.tcc.VerificarAcessoAoTccComponent;

import erp.uniaura.persistence.entities.BancaTccMembro;
import erp.uniaura.persistence.entities.Tcc;
import erp.uniaura.services.common.tcc.BuscarTccComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PesquisarMembrosDaBancaServiceV1 extends BaseService {

    private final VerificarAcessoAoTccComponent verificarAcessoAoTccComponent;

    private final BuscarUsuarioComponent buscarUsuarioComponent;

    private final BuscarTccComponent buscarTccComponent;

    // --- PESQUISA OS MEMBROS DA BANCA DE UM TCC COM PAGINAÇÃO ---
    @Transactional(readOnly = true)
    public PesquisarMembrosDaBancaRetornoV1 pesquisar(Long usuarioUid, PesquisarMembrosDaBancaParamsV1 params) {
        Tcc tcc = buscarTccComponent.buscarPorUid(params.getTccUid());

        verificarAcessoAoTccComponent.validar(tcc, buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid));

        PageableQuery.Result<PesquisarMembrosDaBancaMembroRetornoV1> resultado =
                PageableQuery.<BancaTccMembro, PesquisarMembrosDaBancaMembroRetornoV1>builder()
                        .clazz(BancaTccMembro.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order("+id")
                        .predicate((criteria, from) -> criteria.where(cb().equal(from.get("tcc"), tcc)))
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        PesquisarMembrosDaBancaRetornoV1 retorno = new PesquisarMembrosDaBancaRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE O MEMBRO DA BANCA NO ITEM DE RETORNO DA PESQUISA ---
    private PesquisarMembrosDaBancaMembroRetornoV1 paraRetorno(BancaTccMembro membro) {
        PesquisarMembrosDaBancaMembroRetornoV1 item = new PesquisarMembrosDaBancaMembroRetornoV1();

        item.setUid(membro.getUid());
        item.setProfessorUid(membro.getProfessor().getUid());
        item.setProfessorNome(membro.getProfessor().getUsuario().getNome());
        item.setNota(membro.getNota());
        item.setParecer(membro.getParecer());

        return item;
    }
}
