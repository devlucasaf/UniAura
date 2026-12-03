package erp.uniaura.services.web.turma.pesquisarTurmas.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Curso;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.persistence.entities.Professor;
import erp.uniaura.persistence.entities.Turma;
import erp.uniaura.services.common.curso.BuscarCursoComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PesquisarTurmasServiceV1 extends BaseService {

    private final BuscarCursoComponent buscarCursoComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;

    // --- PESQUISA TURMAS COM PAGINAÇÃO E FILTROS POR CÓDIGO, CURSO E PERÍODO ---
    @Transactional(readOnly = true)
    public PesquisarTurmasRetornoV1 pesquisar(Long usuarioUid, PesquisarTurmasParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        Curso curso = null;
        if (params.getCursoUid() != null) {
            curso = buscarCursoComponent.buscarPorUid(params.getCursoUid());
        }
        Curso cursoFiltrado = curso;

        PageableQuery.Result<PesquisarTurmasTurmaRetornoV1> resultado = PageableQuery.<Turma, PesquisarTurmasTurmaRetornoV1>builder()
                .clazz(Turma.class)
                .entityManager(em())
                .first(params.getDe())
                .limit(params.getQtd())
                .order(params.getOrdem())
                .predicate((criteria, from) -> {
                    List<Predicate> filtros = new ArrayList<>();

                    if (params.getCodigo() != null && !params.getCodigo().isBlank()) {
                        filtros.add(cb().equal(from.get("codigo"), params.getCodigo().trim()));
                    }

                    if (cursoFiltrado != null) {
                        filtros.add(cb().equal(from.get("curso"), cursoFiltrado));
                    }

                    if (params.getPeriodoLetivo() != null && !params.getPeriodoLetivo().isBlank()) {
                        filtros.add(cb().equal(from.get("periodoLetivo"), params.getPeriodoLetivo().trim()));
                    }

                    // --- O PROFESSOR SÓ ENXERGA AS TURMAS EM QUE LECIONA ALGUMA DISCIPLINA ---
                    if (autenticado.getRole() == TipoUsuario.PROFESSOR) {
                        Subquery<Long> lecionadas = criteria.subquery(Long.class);
                        Root<TurmaDisciplina> vinculo = lecionadas.from(TurmaDisciplina.class);

                        lecionadas.select(vinculo.get("id")).where(
                                cb().equal(vinculo.get("turma"), from),
                                cb().equal(vinculo.get("professor").get("usuario"), autenticado));

                        filtros.add(cb().exists(lecionadas));
                    }

                    if (!filtros.isEmpty()) {
                        criteria.where(filtros.toArray(new Predicate[0]));
                    }
                })
                .converter(this::paraRetorno)
                .build()
                .query();

        PesquisarTurmasRetornoV1 retorno = new PesquisarTurmasRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A TURMA NO ITEM DE RETORNO DA PESQUISA ---
    private PesquisarTurmasTurmaRetornoV1 paraRetorno(Turma turma) {
        Professor regente = turma.getProfessorRegente();
        PesquisarTurmasTurmaRetornoV1 item = new PesquisarTurmasTurmaRetornoV1();

        item.setUid(turma.getUid());
        item.setId(turma.getId());
        item.setCodigo(turma.getCodigo());
        item.setCursoUid(turma.getCurso().getUid());
        item.setCursoNome(turma.getCurso().getNome());
        item.setPeriodoLetivo(turma.getPeriodoLetivo());
        item.setSerie(turma.getSerie());
        item.setSala(turma.getSala());
        item.setTurno(turma.getTurno());
        item.setProfessorRegenteId(regente == null ? null : regente.getId());
        item.setProfessorRegenteNome(regente == null ? null : regente.getUsuario().getNome());
        item.setCapacidadeMaxima(turma.getCapacidadeMaxima());
        item.setAtiva(turma.getAtiva());

        return item;
    }
}
