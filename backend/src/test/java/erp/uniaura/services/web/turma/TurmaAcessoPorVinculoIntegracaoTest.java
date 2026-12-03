package erp.uniaura.services.web.turma;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.ProfessorCriado;
import erp.uniaura.suporte.CriadorDeCenario.TurmaCriada;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@TesteDeIntegracao
class TurmaAcessoPorVinculoIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDaSecretaria;

    private ProfessorCriado professorDaTurma;
    private ProfessorCriado professorDeOutraTurma;
    private TurmaCriada turma;
    private TurmaCriada outraTurma;
    private AlunoCriado alunoDaTurma;
    private AlunoCriado colegaDaTurma;
    private AlunoCriado alunoDeOutraTurma;
    private Long disciplinaUid;

    private String tokenDoProfessor;
    private String tokenDoProfessorDeOutraTurma;
    private String tokenDoAluno;
    private String tokenDoAlunoDeOutraTurma;

    // --- MONTA DUAS TURMAS, CADA UMA COM O SEU PROFESSOR E OS SEUS ALUNOS ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDaSecretaria = token(cenario.criarUsuario(TipoUsuario.SECRETARIA).email());

        professorDaTurma = cenario.criarProfessor();
        professorDeOutraTurma = cenario.criarProfessor();
        turma = cenario.criarTurmaComDisciplina(professorDaTurma, 30, true);
        outraTurma = cenario.criarTurmaComDisciplina(professorDeOutraTurma, 30, true);

        alunoDaTurma = cenario.criarAluno();
        colegaDaTurma = cenario.criarAluno();
        alunoDeOutraTurma = cenario.criarAluno();

        matricular(alunoDaTurma, turma);
        matricular(colegaDaTurma, turma);
        matricular(alunoDeOutraTurma, outraTurma);

        disciplinaUid = cenario.consultar(
                "select td.disciplina.uid from TurmaDisciplina td where td.uid = ?1", Long.class, turma.turmaDisciplinaUid());

        tokenDoProfessor = token(professorDaTurma.email());
        tokenDoProfessorDeOutraTurma = token(professorDeOutraTurma.email());
        tokenDoAluno = token(alunoDaTurma.email());
        tokenDoAlunoDeOutraTurma = token(alunoDeOutraTurma.email());
    }

    // --- AUTENTICA E DEVOLVE O TOKEN DO E-MAIL INFORMADO ---
    private String token(String email) {
        return api.entrar(email, CriadorDeCenario.SENHA);
    }

    // --- A SECRETARIA MATRICULA O ALUNO PELO FLUXO REAL ---
    private void matricular(AlunoCriado aluno, TurmaCriada naTurma) {
        Assertions.assertEquals(HttpStatus.OK, api.post("matricularAluno",
                Map.of("alunoUid", aluno.alunoUid(), "turmaUid", naTurma.turmaUid()), tokenDaSecretaria).getStatusCode());
    }

    // --- ENVIA UM GET E DEVOLVE APENAS O STATUS ---
    private HttpStatusCode get(String funcionalidade, Map<String, Object> parametros, String token) {
        return api.get(funcionalidade, parametros, token).getStatusCode();
    }

    // --- RECUSA POR FALTA DE VÍNCULO É 422 (O MESMO DE "NÃO ENCONTRADO"); 200 É O ACESSO LIBERADO ---
    private void assertNegado(HttpStatusCode status) {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, status);
    }

    // --- ACESSO LIBERADO RETORNA 200 ---
    private void assertLiberado(HttpStatusCode status) {
        Assertions.assertEquals(HttpStatus.OK, status);
    }

    // --- ESTES ENDPOINTS NEM ACEITAM O PERFIL ALUNO ---
    private void assertProibido(HttpStatusCode status) {
        Assertions.assertEquals(HttpStatus.FORBIDDEN, status);
    }

    // --- PROFESSOR VÊ NOTAS DE ALUNO DA SUA TURMA, MAS NÃO DE OUTRA TURMA ---
    @Test
    void professorVeNotasDeAlunoDaSuaTurmaMasNaoDeOutraTurma() {
        assertLiberado(get("pesquisarNotasDoAluno", Map.of("alunoUid", alunoDaTurma.alunoUid()), tokenDoProfessor));
        assertNegado(get("pesquisarNotasDoAluno", Map.of("alunoUid", alunoDeOutraTurma.alunoUid()), tokenDoProfessor));
    }

    // --- ALUNO NÃO CONSULTA NOTAS POR ESTE ENDPOINT ---
    @Test
    void alunoNaoConsultaNotasPorEsteEndpoint() {
        assertProibido(get("pesquisarNotasDoAluno", Map.of("alunoUid", alunoDaTurma.alunoUid()), tokenDoAluno));
        assertProibido(get("pesquisarNotasDoAluno", Map.of("alunoUid", colegaDaTurma.alunoUid()), tokenDoAluno));
    }

    // --- PROFESSOR DE OUTRA TURMA NÃO VÊ AS NOTAS DA TURMA ---
    @Test
    void professorDeOutraTurmaNaoVeAsNotasDaTurma() {
        Map<String, Object> parametros = Map.of("turmaUid", turma.turmaUid(), "disciplinaUid", disciplinaUid);

        assertLiberado(get("pesquisarNotasDaTurmaDisciplina", parametros, tokenDoProfessor));
        assertNegado(get("pesquisarNotasDaTurmaDisciplina", parametros, tokenDoProfessorDeOutraTurma));
    }

    // --- ALUNO NÃO VÊ AS NOTAS DA TURMA INTEIRA ---
    @Test
    void alunoNaoVeAsNotasDaTurmaInteira() {
        Map<String, Object> parametros = Map.of("turmaUid", turma.turmaUid(), "disciplinaUid", disciplinaUid);

        assertLiberado(get("pesquisarNotasDaTurmaDisciplina", parametros, tokenDaSecretaria));
        assertProibido(get("pesquisarNotasDaTurmaDisciplina", parametros, tokenDoAluno));
        assertProibido(get("pesquisarNotasDaTurmaDisciplina", parametros, tokenDoAlunoDeOutraTurma));
    }

    // --- BOLETIM SEGUE O MESMO VÍNCULO ---
    @Test
    void boletimSegueOMesmoVinculo() {
        Map<String, Object> doAluno = Map.of("alunoUid", alunoDaTurma.alunoUid(), "periodoLetivo", turma.periodoLetivo());

        assertLiberado(get("consultarBoletim", doAluno, tokenDoProfessor));
        assertLiberado(get("consultarBoletim", doAluno, tokenDaSecretaria));
        assertNegado(get("consultarBoletim", doAluno, tokenDoProfessorDeOutraTurma));
        assertProibido(get("consultarBoletim", doAluno, tokenDoAluno));
    }

    // =============== FREQUÊNCIA ===============

    // --- PERCENTUAL E RESUMO DE FREQUÊNCIA SEGUEM O VÍNCULO ---
    @Test
    void percentualEResumoDeFrequenciaSeguemOVinculo() {
        Map<String, Object> percentual = Map.of("alunoUid", alunoDaTurma.alunoUid(), "disciplinaUid", disciplinaUid);

        // --- 422 TAMBÉM SIGNIFICA "SEM FREQUÊNCIA REGISTRADA"; POR ISSO O QUE SE COMPARA É A MENSAGEM DA RECUSA POR VÍNCULO ---
        assertMensagem("Aluno não encontrado.", api.get(
                "consultarPercentualDePresenca", percentual, tokenDoProfessorDeOutraTurma));
        assertMensagem("O aluno não possui frequência registrada nesta disciplina.", api.get(
                "consultarPercentualDePresenca", percentual, tokenDoProfessor));

        Map<String, Object> resumo = Map.of("alunoUid", alunoDaTurma.alunoUid());

        assertMensagem("Aluno não encontrado.", api.get(
                "consultarResumoDeFrequenciaDoAluno", resumo, tokenDoProfessorDeOutraTurma));
        assertMensagem("O aluno não possui frequência registrada.", api.get(
                "consultarResumoDeFrequenciaDoAluno", resumo, tokenDoProfessor));
    }

    // --- EXIGE 422 E QUE A MENSAGEM DA RESPOSTA CONTENHA O TEXTO ESPERADO ---
    private void assertMensagem(String esperada, ResponseEntity<Map<String, Object>> resposta) {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
        Assertions.assertTrue(String.valueOf(resposta.getBody()).contains(esperada),
                "esperava a mensagem '" + esperada + "', mas veio: " + resposta.getBody());
    }

    // =============== TURMA ===============

    // --- DETALHAR TURMA E LISTAR ALUNOS EXIGEM VÍNCULO ---
    @Test
    void detalharTurmaEListarAlunosExigemVinculo() {
        assertLiberado(get("detalharTurma", Map.of("uid", turma.turmaUid()), tokenDoProfessor));
        assertNegado(get("detalharTurma", Map.of("uid", turma.turmaUid()), tokenDoProfessorDeOutraTurma));
        assertProibido(get("detalharTurma", Map.of("uid", turma.turmaUid()), tokenDoAluno));

        assertLiberado(get("pesquisarAlunosDaTurma", Map.of("turmaUid", turma.turmaUid()), tokenDoProfessor));
        assertNegado(get("pesquisarAlunosDaTurma", Map.of("turmaUid", turma.turmaUid()), tokenDoProfessorDeOutraTurma));

        assertLiberado(get("pesquisarDisciplinasDaTurma", Map.of("turmaUid", turma.turmaUid()), tokenDoProfessor));
        assertNegado(get("pesquisarDisciplinasDaTurma", Map.of("turmaUid", turma.turmaUid()),
                tokenDoProfessorDeOutraTurma));
    }

    // --- LISTAGEM DE TURMAS DO PROFESSOR TRAZ SÓ AS TURMAS EM QUE LECIONA ---
    @Test
    void listagemDeTurmasDoProfessorTrazSoAsTurmasEmQueLeciona() {
        ResponseEntity<Map<String, Object>> resposta = api.get("pesquisarTurmas", Map.of(
                "qtd", 100), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        List<?> lista = (List<?>) resposta.getBody().get("lista");

        Assertions.assertFalse(lista.isEmpty());

        for (Object item : lista) {
            Map<?, ?> turmaListada = (Map<?, ?>) item;
            Assertions.assertNotEquals(outraTurma.turmaUid().longValue(), ((Number) turmaListada.get("uid")).longValue(),
                    "a turma de outro professor não pode aparecer");
        }

        Assertions.assertTrue(lista.stream().anyMatch(item -> ((Number) ((Map<?, ?>) item).get("uid")).longValue() == turma.turmaUid()),
                "a turma do professor tem que aparecer");
    }

    // --- ATIVIDADE SÓ APARECE PARA QUEM TEM VÍNCULO COM A TURMA ---
    @Test
    void atividadeSoApareceParaQuemTemVinculoComATurma() {
        ResponseEntity<Map<String, Object>> criada = api.post("cadastrarAtividade", Map.of(
                "turmaDisciplinaUid", turma.turmaDisciplinaUid(),
                "titulo", "Trabalho 1",
                "tipo", "TRABALHO",
                "dataEntrega", LocalDateTime.now().plusDays(7).toString(),
                "valorMaximo", 10), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, criada.getStatusCode());

        Long atividadeUid = ((Number) criada.getBody().get("uid")).longValue();

        assertLiberado(get("detalharAtividade", Map.of("uid", atividadeUid), tokenDoAluno));
        assertLiberado(get("detalharAtividade", Map.of("uid", atividadeUid), tokenDoProfessor));
        assertNegado(get("detalharAtividade", Map.of("uid", atividadeUid), tokenDoAlunoDeOutraTurma));
        assertNegado(get("detalharAtividade", Map.of("uid", atividadeUid), tokenDoProfessorDeOutraTurma));

        Map<String, Object> daTurma = Map.of("turmaDisciplinaUid", turma.turmaDisciplinaUid());

        assertLiberado(get("pesquisarAtividadesDaTurmaDisciplina", daTurma, tokenDoAluno));
        assertNegado(get("pesquisarAtividadesDaTurmaDisciplina", daTurma, tokenDoAlunoDeOutraTurma));
        assertNegado(get("pesquisarAtividadesDaTurmaDisciplina", daTurma, tokenDoProfessorDeOutraTurma));
    }

    // --- MATERIAIS DA TURMA EXIGEM VÍNCULO ---
    @Test
    void materiaisDaTurmaExigemVinculo() {
        Map<String, Object> daTurma = Map.of("turmaUid", turma.turmaUid(), "disciplinaUid", disciplinaUid);

        assertLiberado(get("pesquisarMateriaisDaTurmaDisciplina", daTurma, tokenDoAluno));
        assertLiberado(get("pesquisarMateriaisDaTurmaDisciplina", daTurma, tokenDoProfessor));
        assertNegado(get("pesquisarMateriaisDaTurmaDisciplina", daTurma, tokenDoAlunoDeOutraTurma));
        assertNegado(get("pesquisarMateriaisDaTurmaDisciplina", daTurma, tokenDoProfessorDeOutraTurma));
    }

    // --- ALUNO COM MATRÍCULA CANCELADA DEIXA DE VER AS ATIVIDADES DA TURMA ---
    @Test
    void alunoComMatriculaCanceladaDeixaDeVerAsAtividadesDaTurma() {
        Map<String, Object> daTurma = Map.of("turmaDisciplinaUid", turma.turmaDisciplinaUid());

        assertLiberado(get("pesquisarAtividadesDaTurmaDisciplina", daTurma, tokenDoAluno));

        cenario.cancelarMatriculas(alunoDaTurma.alunoUid());

        assertNegado(get("pesquisarAtividadesDaTurmaDisciplina", daTurma, tokenDoAluno));
    }
}
