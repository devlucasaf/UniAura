package erp.uniaura.services.web.aluno.pesquisarAlunos.v1;

import cloudsupport.persistence.PageableQuery;
import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.turma.ConsultarUidDasTurmasComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Matricula;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.services.common.aluno.VinculosDeTurma;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PesquisarAlunosServiceV1 extends BaseService {

    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final ConsultarUidDasTurmasComponent consultarUidDasTurmasComponent;

    // --- PESQUISA ALUNOS COM PAGINAÇÃO E FILTRO POR STATUS ---
    @Transactional(readOnly = true)
    public PesquisarAlunosRetornoV1 pesquisarAlunoPaginacao(Long usuarioUid, PesquisarAlunosParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);
        boolean professor = autenticado.getRole() == TipoUsuario.PROFESSOR;

        PageableQuery.Result<PesquisarAlunosAlunoRetornoV1> resultado =
                PageableQuery.<Aluno, PesquisarAlunosAlunoRetornoV1>builder()
                        .clazz(Aluno.class)
                        .entityManager(em())
                        .first(params.getDe())
                        .limit(params.getQtd())
                        .order(params.getOrdem())
                        .predicate((criteria, from) -> {
                            List<Predicate> filtros = new ArrayList<>();

                            if (params.getStatus() != null) {
                                filtros.add(cb().equal(from.get("status"), params.getStatus()));
                            }

                            // --- O PROFESSOR SÓ ENXERGA OS ALUNOS MATRICULADOS EM TURMAS ONDE LECIONA ---
                            if (professor) {
                                Subquery<Long> lecionados = criteria.subquery(Long.class);
                                Root<Matricula> matricula = lecionados.from(Matricula.class);
                                Root<TurmaDisciplina> vinculo = lecionados.from(TurmaDisciplina.class);

                                lecionados.select(matricula.get("id")).where(
                                        cb().equal(matricula.get("aluno"), from),
                                        cb().equal(vinculo.get("turma"), matricula.get("turma")),
                                        matricula.get("status").in(VinculosDeTurma.STATUS_COM_VINCULO),
                                        cb().equal(vinculo.get("professor").get("usuario"), autenticado));

                                filtros.add(cb().exists(lecionados));
                            }

                            if (!filtros.isEmpty()) {
                                criteria.where(filtros.toArray(new Predicate[0]));
                            }
                        })
                        .converter(aluno -> paraRetorno(aluno, professor))
                        .build()
                        .query();

        PesquisarAlunosRetornoV1 retorno = new PesquisarAlunosRetornoV1();

        retorno.setTotal(resultado.getTotal());
        retorno.setLista(resultado.getList());

        return retorno;
    }

    // --- CONVERTE A ENTIDADE ALUNO NO ITEM DE RETORNO DA PESQUISA ---
    private PesquisarAlunosAlunoRetornoV1 paraRetorno(Aluno aluno, boolean ocultarDadosPessoais) {
        Usuario usuario = aluno.getUsuario();

        PesquisarAlunosAlunoRetornoV1 item = new PesquisarAlunosAlunoRetornoV1();

        item.setUid(aluno.getUid());
        item.setNome(usuario.getNome());
        item.setEmail(usuario.getEmail());

        // --- O PROFESSOR NÃO RECEBE CPF, TELEFONE NEM DATA DE NASCIMENTO ---
        if (!ocultarDadosPessoais) {
            item.setCpf(usuario.getCpf());
            item.setTelefone(usuario.getTelefone());
            item.setDataNascimento(usuario.getDataNascimento());
        }

        item.setMatriculaRA(aluno.getMatriculaRA());
        item.setDataIngresso(aluno.getDataIngresso());
        item.setStatus(aluno.getStatus());
        item.setCurso(aluno.getCurso());

        if (aluno.getTurmaAtualId() != null) {
            Map<Long, Long> uids = consultarUidDasTurmasComponent.uidsPorId(Collections.singleton(aluno.getTurmaAtualId()));

            item.setTurmaAtualUid(uids.get(aluno.getTurmaAtualId()));
        }

        return item;
    }
}
