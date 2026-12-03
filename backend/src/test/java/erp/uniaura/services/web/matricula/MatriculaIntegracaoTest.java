package erp.uniaura.services.web.matricula;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusMatricula;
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
import org.springframework.http.ResponseEntity;

import java.util.Map;

@TesteDeIntegracao
class MatriculaIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDaSecretaria;
    private ProfessorCriado professor;

    // --- MONTA O CENÁRIO COM SECRETARIA AUTENTICADA E UM PROFESSOR ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
        professor = cenario.criarProfessor();
    }

    // --- ENVIA O PEDIDO DE MATRÍCULA DO ALUNO NA TURMA COM O TOKEN INFORMADO ---
    private ResponseEntity<Map<String, Object>> matricular(AlunoCriado aluno, TurmaCriada turma, String token) {
        return api.post("matricularAluno", Map.of(
                        "alunoUid", aluno.alunoUid(),
                        "turmaUid", turma.turmaUid()),
                token);
    }

    // --- CONTA AS MATRÍCULAS ATIVAS DO ALUNO ---
    private Long matriculasAtivasDa(AlunoCriado aluno) {
        return cenario.consultar("select count(m) from Matricula m where m.aluno.uid = ?1 and m.status = ?2", Long.class,
                aluno.alunoUid(), StatusMatricula.ATIVA);
    }

    // --- SECRETARIA MATRICULA O ALUNO NA TURMA ---
    @Test
    void secretariaMatriculaOAlunoNaTurma() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        Assertions.assertEquals(HttpStatus.OK, matricular(aluno, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(1L, matriculasAtivasDa(aluno));
    }

    // --- ALUNO NÃO PODE TER DUAS MATRÍCULAS ATIVAS NO MESMO PERÍODO LETIVO ---
    @Test
    void alunoNaoPodeTerDuasMatriculasAtivasNoMesmoPeriodoLetivo() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        Assertions.assertEquals(HttpStatus.OK, matricular(aluno, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, matricular(aluno, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(1L, matriculasAtivasDa(aluno));
    }

    // --- TURMA LOTADA RECUSA NOVA MATRÍCULA ---
    @Test
    void turmaLotadaRecusaNovaMatricula() {
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 1, true);
        AlunoCriado primeiro = cenario.criarAluno();
        AlunoCriado segundo = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, matricular(primeiro, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, matricular(segundo, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(0L, matriculasAtivasDa(segundo));
    }

    // --- TURMA INATIVA NÃO RECEBE MATRÍCULA ---
    @Test
    void turmaInativaNaoRecebeMatricula() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, false);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, matricular(aluno, turma, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(0L, matriculasAtivasDa(aluno));
    }

    // --- MATRÍCULA CANCELADA LIBERA O ALUNO PARA MATRICULAR DE NOVO NO PERÍODO ---
    @Test
    void matriculaCanceladaLiberaOAlunoParaMatricularDeNovoNoPeriodo() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        ResponseEntity<Map<String, Object>> criada = matricular(aluno, turma, tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.OK, criada.getStatusCode());

        Long matriculaUid = ((Number) criada.getBody().get("uid")).longValue();

        Assertions.assertEquals(HttpStatus.OK, api.post("cancelarMatricula", Map.of(
                "uid", matriculaUid), tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(0L, matriculasAtivasDa(aluno));
        Assertions.assertEquals(HttpStatus.OK, matricular(aluno, turma, tokenDaSecretaria).getStatusCode());
    }

    // --- ALUNO NÃO MATRICULA ALUNOS ---
    @Test
    void alunoNaoMatriculaAlunos() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, matricular(aluno, turma, tokenDoAluno).getStatusCode());
        Assertions.assertEquals(0L, matriculasAtivasDa(aluno));
    }

    // --- PROFESSOR NÃO MATRICULA ALUNOS ---
    @Test
    void professorNaoMatriculaAlunos() {
        AlunoCriado aluno = cenario.criarAluno();
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        String tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, matricular(aluno, turma, tokenDoProfessor).getStatusCode());
    }

    // --- MATRÍCULA DE ALUNO INEXISTENTE É RECUSADA ---
    @Test
    void matriculaDeAlunoInexistenteEhRecusada() {
        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        ResponseEntity<Map<String, Object>> resposta = api.post("matricularAluno",
                Map.of("alunoUid", 1L, "turmaUid", turma.turmaUid()), tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }
}