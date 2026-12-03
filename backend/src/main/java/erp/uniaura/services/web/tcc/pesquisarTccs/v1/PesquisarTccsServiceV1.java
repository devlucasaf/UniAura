package erp.uniaura.services.web.tcc.pesquisarTccs.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Join;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.BancaTccMembro;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.Professor;
import erp.uniaura.persistence.entities.Tcc;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;
import erp.uniaura.services.common.professor.BuscarProfessorComponent;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PesquisarTccsServiceV1 extends BaseService {

    private final BuscarUsuarioComponent buscarUsuarioComponent;

    private final BuscarAlunoComponent buscarAlunoComponent;
    private final BuscarProfessorComponent buscarProfessorComponent;

    @Transactional(readOnly = true)
    public PesquisarTccsRetornoV1 pesquisar(Long usuarioUid, PesquisarTccsParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        Aluno aluno = null;
        if (params.getAlunoUid() != null) {
            aluno = buscarAlunoComponent.buscarPorUid(params.getAlunoUid());
        }

        final Aluno alunoFiltrado = aluno;

        Professor orientador = null;
        if (params.getProfessorOrientadorUid() != null) {
            orientador = buscarProfessorComponent.buscarPorUid(params.getProfessorOrientadorUid());
        }
        final Professor orientadorFiltrado = orientador;

        PageableQuery.Result<PesquisarTccsTccRetornoV1> resultado =
                PageableQuery.<Tcc, PesquisarTccsTccRetornoV1>builder()
                        .clazz(Tcc.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order(params.getOrdem())
                        .predicate((criteria, from) -> {
                            List<Predicate> condicoes = new ArrayList<>();

                            if (alunoFiltrado != null) {
                                condicoes.add(cb().equal(from.get("aluno"), alunoFiltrado));
                            }

                            if (orientadorFiltrado != null) {
                                condicoes.add(cb().equal(from.get("professorOrientador"), orientadorFiltrado));
                            }

                            if (params.getStatus() != null) {
                                condicoes.add(cb().equal(from.get("status"), params.getStatus()));
                            }

                            // --- O PROFESSOR SÓ ENXERGA OS TCCs EM QUE É ORIENTADOR, COORIENTADOR OU MEMBRO DA BANCA ---
                            if (autenticado.getRole() == TipoUsuario.PROFESSOR) {
                                Subquery<Long> naBanca = criteria.subquery(Long.class);
                                Root<BancaTccMembro> membro = naBanca.from(BancaTccMembro.class);

                                naBanca.select(membro.get("id")).where(
                                        cb().equal(membro.get("tcc"), from),
                                        cb().equal(membro.get("professor").get("usuario"), autenticado));

                                Join<Tcc, Professor> coorientador = from.join("professorCoorientador", JoinType.LEFT);

                                condicoes.add(cb().or(
                                        cb().equal(from.get("professorOrientador").get("usuario"), autenticado),
                                        cb().equal(coorientador.get("usuario"), autenticado),
                                        cb().exists(naBanca)));
                            }

                            if (!condicoes.isEmpty()) {
                                criteria.where(condicoes.toArray(new Predicate[0]));
                            }
                        })
                        .converter(this::paraRetorno)
                        .build()
                        .query();

        PesquisarTccsRetornoV1 retorno = new PesquisarTccsRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    private PesquisarTccsTccRetornoV1 paraRetorno(Tcc tcc) {
        PesquisarTccsTccRetornoV1 item = new PesquisarTccsTccRetornoV1();

        item.setUid(tcc.getUid());
        item.setAlunoUid(tcc.getAluno().getUid());
        item.setAlunoNome(tcc.getAluno().getUsuario().getNome());
        item.setTitulo(tcc.getTitulo());
        item.setProfessorOrientadorNome(tcc.getProfessorOrientador().getUsuario().getNome());
        item.setPeriodoLetivo(tcc.getPeriodoLetivo());
        item.setStatus(tcc.getStatus());
        item.setNotaFinal(tcc.getNotaFinal());
        item.setDataDefesa(tcc.getDataDefesa());

        return item;
    }
}
