package erp.uniaura.services.web.academico.consultarMeuHistoricoEscolar.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.Frequencia;
import erp.uniaura.persistence.entities.Nota;
import erp.uniaura.persistence.entities.TurmaDisciplina;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;
import erp.uniaura.services.common.frequencia.CalcularPercentualDePresencaComponent;
import erp.uniaura.services.common.frequencia.PercentualDePresenca;
import erp.uniaura.services.common.nota.ListarNotasDoAlunoComponent;
import erp.uniaura.services.common.turma.ListarTurmasDoAlunoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConsultarMeuHistoricoEscolarServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;
    private final ListarTurmasDoAlunoComponent listarTurmasDoAlunoComponent;
    private final ListarNotasDoAlunoComponent listarNotasDoAlunoComponent;
    private final CalcularPercentualDePresencaComponent calcularPercentualDePresencaComponent;

    // --- JUNTA, POR DISCIPLINA, AS NOTAS, A MÉDIA PONDERADA E A FREQUÊNCIA DO ALUNO LOGADO ---
    @Transactional(readOnly = true)
    public ConsultarMeuHistoricoEscolarRetornoV1 consultar(Long usuarioId) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioId(usuarioId);
        List<Nota> notas = listarNotasDoAlunoComponent.listar(aluno);

        // --- PRIMEIRO AS DISCIPLINAS DAS TURMAS ATUAIS, DEPOIS AS QUE SÓ APARECEM NAS NOTAS ---
        Map<Long, TurmaDisciplina> disciplinas = new LinkedHashMap<>();

        for (TurmaDisciplina turmaDisciplina : listarTurmasDoAlunoComponent.listar(aluno)) {
            disciplinas.put(turmaDisciplina.getId(), turmaDisciplina);
        }

        for (Nota nota : notas) {
            disciplinas.putIfAbsent(nota.getTurmaDisciplina().getId(), nota.getTurmaDisciplina());
        }

        List<ConsultarMeuHistoricoEscolarDisciplinaRetornoV1> lista = new ArrayList<>();

        for (TurmaDisciplina turmaDisciplina : disciplinas.values()) {
            List<Nota> notasDaDisciplina = new ArrayList<>();

            for (Nota nota : notas) {
                if (nota.getTurmaDisciplina().getId().equals(turmaDisciplina.getId())) {
                    notasDaDisciplina.add(nota);
                }
            }

            lista.add(montarDisciplina(aluno, turmaDisciplina, notasDaDisciplina));
        }

        ConsultarMeuHistoricoEscolarRetornoV1 retorno = new ConsultarMeuHistoricoEscolarRetornoV1();

        retorno.setAlunoNome(aluno.getUsuario().getNome());
        retorno.setMatriculaRA(aluno.getMatriculaRA());
        retorno.setCurso(aluno.getCurso());
        retorno.setMediaGeral(mediaPonderada(notas));
        retorno.setDisciplinas(lista);

        return retorno;
    }

    // --- MONTA O RESUMO DE UMA DISCIPLINA: NOTAS, MÉDIA E FREQUÊNCIA ---
    private ConsultarMeuHistoricoEscolarDisciplinaRetornoV1 montarDisciplina(Aluno aluno, TurmaDisciplina turmaDisciplina, List<Nota> notasDaDisciplina) {
        List<Frequencia> frequencias = em()
                .createQuery("select f from Frequencia f where f.aluno = :aluno and f.aula.turmaDisciplina = :turmaDisciplina", Frequencia.class)
                .setParameter("aluno", aluno)
                .setParameter("turmaDisciplina", turmaDisciplina)
                .getResultList();

        PercentualDePresenca presenca = calcularPercentualDePresencaComponent.calcular(frequencias);

        List<ConsultarMeuHistoricoEscolarNotaRetornoV1> itensDeNota = new ArrayList<>();

        for (Nota nota : notasDaDisciplina) {
            ConsultarMeuHistoricoEscolarNotaRetornoV1 item = new ConsultarMeuHistoricoEscolarNotaRetornoV1();

            item.setPeriodoAvaliacao(nota.getPeriodoAvaliacao());
            item.setTipoAvaliacao(nota.getTipoAvaliacao());
            item.setValor(nota.getValor());
            item.setPeso(nota.getPeso());
            itensDeNota.add(item);
        }

        ConsultarMeuHistoricoEscolarDisciplinaRetornoV1 disciplina = new ConsultarMeuHistoricoEscolarDisciplinaRetornoV1();

        disciplina.setDisciplinaCodigo(turmaDisciplina.getDisciplina().getCodigo());
        disciplina.setDisciplinaNome(turmaDisciplina.getDisciplina().getNome());
        disciplina.setCargaHoraria(turmaDisciplina.getDisciplina().getCargaHoraria());
        disciplina.setTurmaCodigo(turmaDisciplina.getTurma().getCodigo());
        disciplina.setProfessorNome(turmaDisciplina.getProfessor().getUsuario().getNome());
        disciplina.setMedia(mediaPonderada(notasDaDisciplina));
        disciplina.setTotalAulas(presenca.totalAulas());
        disciplina.setFaltas(presenca.faltas());
        disciplina.setPercentualPresenca(presenca.percentual());
        disciplina.setNotas(itensDeNota);

        return disciplina;
    }

    // --- CALCULA A MÉDIA PONDERADA PELO PESO DAS NOTAS ---
    private BigDecimal mediaPonderada(List<Nota> notas) {
        BigDecimal soma = BigDecimal.ZERO;
        BigDecimal pesos = BigDecimal.ZERO;

        for (Nota nota : notas) {
            soma = soma.add(nota.getValor().multiply(nota.getPeso()));
            pesos = pesos.add(nota.getPeso());
        }

        if (pesos.signum() == 0) {
            return null;
        }

        return soma.divide(pesos, 2, RoundingMode.HALF_UP);
    }
}
