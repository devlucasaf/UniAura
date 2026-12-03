package erp.uniaura.services.web.comunicado;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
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
class ComunicadoAcessoPorVinculoIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoProfessor;
    private String tokenDaSecretaria;
    private TurmaCriada turmaDoProfessor;
    private TurmaCriada turmaDeOutroProfessor;

    // --- MONTA UM PROFESSOR COM A SUA TURMA E UMA TURMA DE OUTRO PROFESSOR ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);

        ProfessorCriado professor = cenario.criarProfessor();
        ProfessorCriado outroProfessor = cenario.criarProfessor();

        turmaDoProfessor = cenario.criarTurmaComDisciplina(professor, 30, true);
        turmaDeOutroProfessor = cenario.criarTurmaComDisciplina(outroProfessor, 30, true);

        tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);
        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
    }

    // --- PUBLICA UM COMUNICADO, COM TURMA OPCIONAL ---
    private ResponseEntity<Map<String, Object>> publicar(String publicoAlvo, Long turmaUid, String token) {
        if (turmaUid == null) {
            return api.post("cadastrarComunicado", Map.of(
                    "titulo", "Aviso",
                    "mensagem", "Texto do aviso",
                    "publicoAlvo", publicoAlvo), token);
        }

        return api.post("cadastrarComunicado", Map.of(
                "titulo", "Aviso",
                "mensagem", "Texto do aviso",
                "publicoAlvo", publicoAlvo,
                "turmaUid", turmaUid), token);
    }

    // --- PROFESSOR PUBLICA PARA A SUA TURMA ---
    @Test
    void professorPublicaParaASuaTurma() {
        Assertions.assertEquals(HttpStatus.OK, publicar("TURMA", turmaDoProfessor.turmaUid(), tokenDoProfessor).getStatusCode());
    }

    // --- PROFESSOR NÃO PUBLICA PARA TURMA DE OUTRO PROFESSOR ---
    @Test
    void professorNaoPublicaParaTurmaDeOutroProfessor() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                publicar("TURMA", turmaDeOutroProfessor.turmaUid(), tokenDoProfessor).getStatusCode());
    }

    // --- PROFESSOR NÃO PUBLICA PARA TODA A ESCOLA ---
    @Test
    void professorNaoPublicaParaTodaAEscola() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, publicar(
                "TODOS", null, tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, publicar(
                "ALUNOS", null, tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, publicar(
                "PROFESSORES", null, tokenDoProfessor).getStatusCode());
    }

    // --- SECRETARIA CONTINUA PUBLICANDO PARA QUALQUER PÚBLICO ---
    @Test
    void secretariaContinuaPublicandoParaQualquerPublico() {
        Assertions.assertEquals(HttpStatus.OK, publicar("TODOS", null, tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, publicar(
                "TURMA", turmaDeOutroProfessor.turmaUid(), tokenDaSecretaria).getStatusCode());
    }

    // --- PROFESSOR NÃO ALTERA O PRÓPRIO COMUNICADO PARA TURMA ALHEIA ---
    @Test
    void professorNaoAlteraOProprioComunicadoParaTurmaAlheia() {
        Long uid = ((Number) publicar("TURMA", turmaDoProfessor.turmaUid(), tokenDoProfessor)
                .getBody().get("uid")).longValue();

        ResponseEntity<Map<String, Object>> resposta = api.post("alterarComunicado", Map.of(
                "uid", uid, "titulo",
                "Aviso",
                "mensagem", "Texto",
                "publicoAlvo", "TURMA",
                "turmaUid", turmaDeOutroProfessor.turmaUid()), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }
}
