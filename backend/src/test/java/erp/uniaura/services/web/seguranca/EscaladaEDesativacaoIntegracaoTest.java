package erp.uniaura.services.web.seguranca;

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

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@TesteDeIntegracao
class EscaladaEDesativacaoIntegracaoTest {

    private static final byte[] PDF = "%PDF-1.4 material".getBytes(StandardCharsets.UTF_8);

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private ProfessorCriado professor;
    private ProfessorCriado outroProfessor;
    private TurmaCriada turma;
    private TurmaCriada turmaDoOutro;
    private String tokenDoProfessor;
    private String tokenDoAdmin;
    private String tokenDoCoordenador;

    // --- DOIS PROFESSORES, CADA UM COM A SUA TURMA ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        professor = cenario.criarProfessor();
        outroProfessor = cenario.criarProfessor();
        turma = cenario.criarTurmaComDisciplina(professor, 30, true);
        turmaDoOutro = cenario.criarTurmaComDisciplina(outroProfessor, 30, true);

        tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);
        tokenDoAdmin = api.entrar(cenario.criarUsuario(TipoUsuario.ADMIN).email(), CriadorDeCenario.SENHA);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
    }

    // --- CRIA UMA ATIVIDADE NA TURMA DO PROFESSOR E DEVOLVE O UID ---
    private Long criarAtividade() {
        ResponseEntity<Map<String, Object>> criada = api.post("cadastrarAtividade", Map.of(
                "turmaDisciplinaUid", turma.turmaDisciplinaUid(), "titulo", "Trabalho", "tipo", "TRABALHO",
                "dataEntrega", LocalDateTime.now().plusDays(7).toString(), "valorMaximo", 10), tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, criada.getStatusCode());

        return ((Number) criada.getBody().get("uid")).longValue();
    }

    // --- ALTERA A ATIVIDADE, PODENDO MOVÊ-LA PARA OUTRA DISCIPLINA ---
    private HttpStatus alterarAtividade(Long uid, Long paraTurmaDisciplina) {
        return HttpStatus.valueOf(api.post("alterarAtividade", Map.of(
                        "uid", uid, "turmaDisciplinaUid", paraTurmaDisciplina, "titulo", "Trabalho", "tipo", "TRABALHO",
                        "dataEntrega", LocalDateTime.now().plusDays(8).toString(), "valorMaximo", 10), tokenDoProfessor)
                .getStatusCode().value());
    }

    // --- PROFESSOR NÃO MOVE ATIVIDADE PARA DISCIPLINA DE OUTRO PROFESSOR ---
    @Test
    void professorNaoMoveAtividadeParaDisciplinaDeOutroProfessor() {
        Long atividadeUid = criarAtividade();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, alterarAtividade(atividadeUid, turmaDoOutro.turmaDisciplinaUid()));
        Assertions.assertEquals(HttpStatus.OK, alterarAtividade(atividadeUid, turma.turmaDisciplinaUid()), "alterar sem mudar de turma continua valendo");
    }

    // --- CRIA UM MATERIAL NA TURMA DO PROFESSOR E DEVOLVE O UID ---
    private Long criarMaterial() {
        ResponseEntity<Map<String, Object>> criado = api.postMultipartComArquivo("cadastrarMaterial", Map.of(
                        "turmaDisciplinaUid", turma.turmaDisciplinaUid(), "titulo", "Apostila", "tipo", "PDF"),
                "arquivo", "apostila.pdf", PDF, tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, criado.getStatusCode());

        return ((Number) criado.getBody().get("uid")).longValue();
    }

    // --- ALTERA O MATERIAL, PODENDO MOVÊ-LO PARA OUTRA DISCIPLINA ---
    private HttpStatus alterarMaterial(Long uid, Long paraTurmaDisciplina) {
        return HttpStatus.valueOf(api.postMultipart("alterarMaterial", Map.of(
                        "uid", uid, "turmaDisciplinaUid", paraTurmaDisciplina,
                        "titulo", "Apostila 2",
                        "tipo", "PDF"), tokenDoProfessor)
                .getStatusCode().value());
    }

    // --- PROFESSOR NÃO MOVE MATERIAL PARA DISCIPLINA DE OUTRO PROFESSOR ---
    @Test
    void professorNaoMoveMaterialParaDisciplinaDeOutroProfessor() {
        Long materialUid = criarMaterial();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, alterarMaterial(materialUid, turmaDoOutro.turmaDisciplinaUid()));
        Assertions.assertEquals(HttpStatus.OK, alterarMaterial(materialUid, turma.turmaDisciplinaUid()));
    }

    // --- REGISTRA UMA AULA PARA O PROFESSOR INFORMADO COM O TOKEN DADO ---
    private HttpStatus cadastrarAula(Long professorUid, String token) {
        return HttpStatus.valueOf(api.post("cadastrarAula", Map.of(
                "turmaDisciplinaUid", turma.turmaDisciplinaUid(), "dataAula", LocalDate.now().toString(),
                "professorUid", professorUid), token).getStatusCode().value());
    }

    // --- PROFESSOR SÓ REGISTRA AULA EM SEU PRÓPRIO NOME ---
    @Test
    void professorSoRegistraAulaEmSeuProprioNome() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarAula(outroProfessor.professorUid(), tokenDoProfessor));
        Assertions.assertEquals(HttpStatus.OK, cadastrarAula(professor.professorUid(), tokenDoProfessor));
    }

    // --- COORDENAÇÃO REGISTRA AULA EM NOME DE OUTRO PROFESSOR ---
    @Test
    void coordenacaoRegistraAulaEmNomeDeOutroProfessor() {
        Assertions.assertEquals(HttpStatus.OK, cadastrarAula(outroProfessor.professorUid(), tokenDoCoordenador));
    }

    // --- CONSULTA SE O USUÁRIO ESTÁ ATIVO PELO E-MAIL ---
    private Boolean usuarioAtivo(String email) {
        return cenario.consultar("select u.ativo from Usuario u where u.email = ?1", Boolean.class, email);
    }

    // --- TENTA AUTENTICAR COM O E-MAIL E A SENHA PADRÃO ---
    private HttpStatus tentarEntrar(String email) {
        return HttpStatus.valueOf(api.post("autenticarUsuario", Map.of("email", email, "senha", CriadorDeCenario.SENHA), null)
                .getStatusCode().value());
    }

    // --- REMOVER FUNCIONÁRIO DESATIVA O USUÁRIO ---
    @Test
    void removerFuncionarioDesativaOUsuario() {
        String email = "func-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        ResponseEntity<Map<String, Object>> criado = api.post("cadastrarFuncionario", Map.of(
                "nome", "Funcionário",
                "email", email,
                "senha", CriadorDeCenario.SENHA,
                "cargo", "BIBLIOTECARIO",
                "dataAdmissao",
                LocalDate.now().toString()), tokenDoAdmin);

        Assertions.assertEquals(HttpStatus.OK, criado.getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, tentarEntrar(email));

        Long uid = ((Number) criado.getBody().get("uid")).longValue();

        Assertions.assertEquals(HttpStatus.OK, api.post("removerFuncionario", Map.of(
                "uid", uid), tokenDoAdmin).getStatusCode());

        Assertions.assertFalse(usuarioAtivo(email));
        Assertions.assertNotEquals(HttpStatus.OK, tentarEntrar(email), "usuário de funcionário removido não pode mais entrar");
    }

    // --- REMOVER PROFESSOR DESATIVA O USUÁRIO ---
    @Test
    void removerProfessorDesativaOUsuario() {
        ProfessorCriado semTurma = cenario.criarProfessor();

        Assertions.assertEquals(HttpStatus.OK, api.post("removerProfessor", Map.of(
                "uid", semTurma.professorUid()), tokenDoAdmin).getStatusCode());

        Assertions.assertFalse(usuarioAtivo(semTurma.email()));
        Assertions.assertNotEquals(HttpStatus.OK, tentarEntrar(semTurma.email()));
    }

    // --- REMOVER ALUNO DESATIVA O USUÁRIO ---
    @Test
    void removerAlunoDesativaOUsuario() {
        AlunoCriado aluno = cenario.criarAluno();

        Assertions.assertEquals(HttpStatus.OK, api.post("removerAluno", Map.of(
                "uid", aluno.alunoUid()), tokenDoAdmin).getStatusCode());

        Assertions.assertFalse(usuarioAtivo(aluno.email()));
        Assertions.assertNotEquals(HttpStatus.OK, tentarEntrar(aluno.email()));
    }

    // --- REMOVER RESPONSÁVEL DESATIVA O USUÁRIO ---
    @Test
    void removerResponsavelDesativaOUsuario() {
        String email = "resp-" + UUID.randomUUID() + "@teste.uniaura.edu.br";
        ResponseEntity<Map<String, Object>> criado = api.post("cadastrarResponsavel", Map.of(
                "nome", "Responsável",
                "email", email,
                "senha", CriadorDeCenario.SENHA,
                "parentesco", "MAE"), tokenDoAdmin);

        Assertions.assertEquals(HttpStatus.OK, criado.getStatusCode());

        Long uid = ((Number) criado.getBody().get("uid")).longValue();

        Assertions.assertEquals(HttpStatus.OK, api.post("removerResponsavel", Map.of("uid", uid),
                tokenDoAdmin).getStatusCode());

        Assertions.assertFalse(usuarioAtivo(email));
        Assertions.assertNotEquals(HttpStatus.OK, tentarEntrar(email));
    }
}
