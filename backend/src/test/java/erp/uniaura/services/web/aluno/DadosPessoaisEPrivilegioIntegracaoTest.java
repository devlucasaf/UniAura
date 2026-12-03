package erp.uniaura.services.web.aluno;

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
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@TesteDeIntegracao
class DadosPessoaisEPrivilegioIntegracaoTest {

    private static final String CPF = "123.456.789-09";
    private static final String CPF_DO_ALUNO_DO_PROFESSOR = "111.222.333-96";
    private static final String CPF_DO_PROFESSOR = "222.333.444-05";
    private static final String CPF_DO_COLEGA = "333.444.555-14";
    private static final String TELEFONE = "(11) 99999-0000";

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste      api;
    private ProfessorCriado professor;
    private ProfessorCriado colega;
    private AlunoCriado     alunoDoProfessor;
    private AlunoCriado     alunoDoColega;
    private String          tokenDoProfessor;
    private String          tokenDaSecretaria;
    private String          tokenDoAdmin;

    // --- UM PROFESSOR COM UM ALUNO, E UM COLEGA COM OUTRO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);

        professor = cenario.criarProfessor();
        colega = cenario.criarProfessor();

        TurmaCriada turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        TurmaCriada turmaDoColega = cenario.criarTurmaComDisciplina(colega, 30, true);

        alunoDoProfessor = cenario.criarAluno();
        alunoDoColega = cenario.criarAluno();

        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
        tokenDoAdmin = api.entrar(cenario.criarUsuario(TipoUsuario.ADMIN).email(), CriadorDeCenario.SENHA);
        tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);

        api.post("matricularAluno", Map.of("alunoUid", alunoDoProfessor.alunoUid(),
                "turmaUid", turma.turmaUid()), tokenDaSecretaria);
        api.post("matricularAluno", Map.of("alunoUid", alunoDoColega.alunoUid(),
                "turmaUid", turmaDoColega.turmaUid()), tokenDaSecretaria);

        cenario.definirDadosPessoais(alunoDoProfessor.usuarioUid(), CPF_DO_ALUNO_DO_PROFESSOR,
                TELEFONE, LocalDate.of(2000, 5, 17));
        cenario.definirDadosPessoais(alunoDoColega.usuarioUid(), CPF,
                TELEFONE, LocalDate.of(2000, 5, 17));
        cenario.definirDadosPessoais(professor.usuarioUid(), CPF_DO_PROFESSOR,
                TELEFONE, LocalDate.of(2000, 5, 17));
        cenario.definirDadosPessoais(colega.usuarioUid(), CPF_DO_COLEGA,
                TELEFONE, LocalDate.of(2000, 5, 17));
    }

    // --- PROFESSOR VÊ O ALUNO DA SUA TURMA, MAS SEM DADOS PESSOAIS ---
    @Test
    void professorVeOAlunoDaSuaTurmaSemDadosPessoais() {
        ResponseEntity<Map<String, Object>> resposta = api.get("detalharAluno", Map.of("uid", alunoDoProfessor.alunoUid()), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertNotNull(resposta.getBody().get("nome"));
        Assertions.assertNull(resposta.getBody().get("cpf"));
        Assertions.assertNull(resposta.getBody().get("telefone"));
        Assertions.assertNull(resposta.getBody().get("dataNascimento"));
    }

    // --- PROFESSOR NÃO DETALHA ALUNO DE OUTRA TURMA ---
    @Test
    void professorNaoDetalhaAlunoDeOutraTurma() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.get("detalharAluno", Map.of("uid", alunoDoColega.alunoUid()), tokenDoProfessor).getStatusCode());
    }

    // --- SECRETARIA CONTINUA VENDO OS DADOS PESSOAIS DO ALUNO ---
    @Test
    void secretariaContinuaVendoOsDadosPessoaisDoAluno() {
        ResponseEntity<Map<String, Object>> resposta = api.get("detalharAluno", Map.of("uid", alunoDoColega.alunoUid()), tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
        Assertions.assertEquals(CPF, resposta.getBody().get("cpf"));
        Assertions.assertEquals(TELEFONE, resposta.getBody().get("telefone"));
    }

    // --- LISTAGEM DO PROFESSOR TRAZ SÓ SEUS ALUNOS E SEM DADOS PESSOAIS ---
    @Test
    void listagemDoProfessorTrazSoSeusAlunosESemDadosPessoais() {
        ResponseEntity<Map<String, Object>> resposta = api.get("pesquisarAlunos", Map.of("qtd", 100), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        List<?> lista = (List<?>) resposta.getBody().get("lista");

        Assertions.assertEquals(1, lista.size(), "o professor só leciona para um aluno");

        Map<?, ?> item = (Map<?, ?>) lista.get(0);

        Assertions.assertEquals(alunoDoProfessor.alunoUid().longValue(), ((Number) item.get("uid")).longValue());
        Assertions.assertNull(item.get("cpf"));
        Assertions.assertNull(item.get("telefone"));
        Assertions.assertNull(item.get("dataNascimento"));
    }

    // --- A LISTAGEM VAI POR RA, QUE NOS TESTES É ALEATÓRIO, E O BANCO DE TESTES ACUMULA MILHARES DE ALUNOS ---
    @Test
    void listagemDaSecretariaTrazOsDadosPessoais() {
        int porPagina = 100;
        int de = 0;
        long total = Long.MAX_VALUE;
        Object cpfEncontrado = null;

        while (cpfEncontrado == null && de < total) {
            ResponseEntity<Map<String, Object>> resposta = api.get("pesquisarAlunos", Map.of("qtd",
                    porPagina, "de", de), tokenDaSecretaria);

            Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

            total = ((Number) resposta.getBody().get("total")).longValue();

            for (Object item : (List<?>) resposta.getBody().get("lista")) {
                Map<?, ?> aluno = (Map<?, ?>) item;

                if (alunoDoColega.alunoUid().longValue() == ((Number) aluno.get("uid")).longValue()) {
                    cpfEncontrado = aluno.get("cpf");
                }
            }

            de += porPagina;
        }

        Assertions.assertEquals(CPF, cpfEncontrado, "a secretaria recebe o CPF do aluno na listagem");
    }

    // --- PROFESSOR SÓ VÊ OS PRÓPRIOS DADOS PESSOAIS NO DETALHE DE PROFESSOR ---
    @Test
    void professorSoVeOsPropriosDadosPessoaisNoDetalheDeProfessor() {
        ResponseEntity<Map<String, Object>> proprio = api.get("detalharProfessor",
                Map.of("uid", professor.professorUid()), tokenDoProfessor);
        ResponseEntity<Map<String, Object>> doColega = api.get("detalharProfessor",
                Map.of("uid", colega.professorUid()), tokenDoProfessor);

        Assertions.assertEquals(CPF_DO_PROFESSOR, proprio.getBody().get("cpf"));
        Assertions.assertEquals(HttpStatus.OK, doColega.getStatusCode());
        Assertions.assertNull(doColega.getBody().get("cpf"));
        Assertions.assertNull(doColega.getBody().get("telefone"));
        Assertions.assertNull(doColega.getBody().get("dataNascimento"));
    }

    // --- MONTA O CORPO DE CADASTRO DE UM FUNCIONÁRIO ---
    private Map<String, Object> funcionario(String cargo) {
        return Map.of(
                "nome", "Funcionário de teste",
                "email", "func-" + UUID.randomUUID() + "@teste.uniaura.edu.br",
                "senha", CriadorDeCenario.SENHA,
                "cargo", cargo,
                "dataAdmissao", LocalDate.now().toString());
    }

    // --- CADASTRA UM FUNCIONÁRIO E DEVOLVE O UID ---
    private Long cadastrarFuncionario(String cargo, String token) {
        ResponseEntity<Map<String, Object>> resposta = api.post("cadastrarFuncionario", funcionario(cargo), token);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- MONTA O CORPO DE ALTERAÇÃO DE UM FUNCIONÁRIO ---
    private Map<String, Object> alteracao(Long uid, String cargo) {
        return Map.of(
                "uid", uid,
                "nome", "Nome alterado",
                "email", "alterado-" + UUID.randomUUID() + "@teste.uniaura.edu.br",
                "cargo", cargo,
                "dataAdmissao", LocalDate.now().toString());
    }

    // --- SECRETARIA NÃO CADASTRA ADMIN NEM COORDENADOR ---
    @Test
    void secretariaNaoCadastraAdminNemCoordenador() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("cadastrarFuncionario",
                funcionario("ADMIN"), tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("cadastrarFuncionario",
                funcionario("COORDENADOR"), tokenDaSecretaria).getStatusCode());
    }

    // --- SECRETARIA CADASTRA CARGOS SEM PODER ADMINISTRATIVO ---
    @Test
    void secretariaCadastraCargosSemPoderAdministrativo() {
        Assertions.assertEquals(HttpStatus.OK, api.post("cadastrarFuncionario", funcionario("BIBLIOTECARIO"),
                tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, api.post("cadastrarFuncionario", funcionario("FINANCEIRO"),
                tokenDaSecretaria).getStatusCode());
    }

    // --- ADMIN CADASTRA ADMIN ---
    @Test
    void adminCadastraAdmin() {
        cadastrarFuncionario("ADMIN", tokenDoAdmin);
    }

    // --- SECRETARIA NÃO SE PROMOVE NEM PROMOVE OUTRO PARA ADMIN ---
    @Test
    void secretariaNaoSePromoveNemPromoveOutroParaAdmin() {
        Long uid = cadastrarFuncionario("BIBLIOTECARIO", tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("alterarFuncionario", alteracao(uid, "ADMIN"), tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("alterarFuncionario", alteracao(uid, "COORDENADOR"), tokenDaSecretaria).getStatusCode());
    }

    // --- SECRETARIA NÃO ALTERA NEM REMOVE UM ADMIN EXISTENTE ---
    @Test
    void secretariaNaoAlteraNemRemoveUmAdminExistente() {
        Long adminUid = cadastrarFuncionario("ADMIN", tokenDoAdmin);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("alterarFuncionario", alteracao(adminUid, "ADMIN"), tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("alterarFuncionario", alteracao(adminUid, "SECRETARIA"), tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("removerFuncionario", Map.of("uid", adminUid), tokenDaSecretaria).getStatusCode());
    }

    // --- ADMIN ALTERA E PROMOVE NORMALMENTE ---
    @Test
    void adminAlteraEPromoveNormalmente() {
        Long uid = cadastrarFuncionario("BIBLIOTECARIO", tokenDaSecretaria);

        Assertions.assertEquals(HttpStatus.OK, api.post("alterarFuncionario",
                alteracao(uid, "COORDENADOR"), tokenDoAdmin).getStatusCode());
    }
}
