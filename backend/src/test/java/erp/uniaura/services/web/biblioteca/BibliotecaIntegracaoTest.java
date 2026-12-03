package erp.uniaura.services.web.biblioteca;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusMulta;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.UsuarioCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@TesteDeIntegracao
class BibliotecaIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoBibliotecario;
    private AlunoCriado aluno;
    private Long exemplar;

    // --- MONTA O CENÁRIO COM BIBLIOTECÁRIO, ALUNO E EXEMPLAR DISPONÍVEL ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);

        UsuarioCriado bibliotecario = cenario.criarUsuario(TipoUsuario.BIBLIOTECARIO);

        tokenDoBibliotecario = api.entrar(bibliotecario.email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        exemplar = cenario.criarExemplarDisponivel();
    }

    // --- SOLICITA O EMPRÉSTIMO DO EXEMPLAR PARA O ALUNO ---
    private ResponseEntity<Map<String, Object>> emprestar() {
        return api.post("registrarEmprestimo",
                Map.of("usuarioUid", aluno.usuarioUid(), "exemplarUid", exemplar), tokenDoBibliotecario);
    }

    // --- REALIZA O EMPRÉSTIMO E DEVOLVE O UID DO EMPRÉSTIMO ---
    private Long emprestarComSucesso() {
        ResponseEntity<Map<String, Object>> resposta = emprestar();

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- CONSULTA O STATUS ATUAL DO EXEMPLAR ---
    private StatusExemplar statusDoExemplar() {
        return cenario.consultar("select e.status from Exemplar e where e.uid = ?1", StatusExemplar.class, exemplar);
    }

    // --- EMPRÉSTIMO MARCA O EXEMPLAR COMO EMPRESTADO ---
    @Test
    void emprestimoMarcaOExemplarComoEmprestado() {
        emprestarComSucesso();

        Assertions.assertEquals(StatusExemplar.EMPRESTADO, statusDoExemplar());
    }

    // --- EXEMPLAR EMPRESTADO NÃO PODE SER EMPRESTADO DE NOVO ---
    @Test
    void exemplarEmprestadoNaoPodeSerEmprestadoDeNovo() {
        emprestarComSucesso();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, emprestar().getStatusCode());
    }

    // --- DEVOLUÇÃO LIBERA O EXEMPLAR ---
    @Test
    void devolucaoLiberaOExemplar() {
        Long emprestimo = emprestarComSucesso();

        Assertions.assertEquals(HttpStatus.OK, api.post("devolverEmprestimo",
                Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode());
        Assertions.assertEquals(StatusExemplar.DISPONIVEL, statusDoExemplar());
    }

    // --- EMPRÉSTIMO JÁ DEVOLVIDO NÃO PODE SER DEVOLVIDO DE NOVO ---
    @Test
    void emprestimoJaDevolvidoNaoPodeSerDevolvidoDeNovo() {
        Long emprestimo = emprestarComSucesso();

        Assertions.assertEquals(HttpStatus.OK, api.post("devolverEmprestimo",
                Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("devolverEmprestimo", Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode());
    }

    // --- DEVOLUÇÃO NO PRAZO NÃO GERA MULTA ---
    @Test
    void devolucaoNoPrazoNaoGeraMulta() {
        Long emprestimo = emprestarComSucesso();

        api.post("devolverEmprestimo", Map.of("uid", emprestimo), tokenDoBibliotecario);

        Long multas = cenario.consultar("select count(m) from Multa m where m.emprestimo.uid = ?1", Long.class, emprestimo);

        Assertions.assertEquals(0L, multas);
    }

    // --- DEVOLUÇÃO ATRASADA GERA MULTA PENDENTE E BLOQUEIA NOVO EMPRÉSTIMO ---
    @Test
    void devolucaoAtrasadaGeraMultaPendenteEBloqueiaNovoEmprestimo() {
        Long emprestimo = emprestarComSucesso();

        cenario.atrasarEmprestimo(emprestimo, 3);

        Assertions.assertEquals(HttpStatus.OK, api.post("devolverEmprestimo",
                Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode());

        Integer dias = cenario.consultar("select m.diasAtraso from Multa m where m.emprestimo.uid = ?1", Integer.class, emprestimo);
        StatusMulta status = cenario.consultar("select m.status from Multa m where m.emprestimo.uid = ?1", StatusMulta.class, emprestimo);

        Assertions.assertEquals(3, dias);
        Assertions.assertEquals(StatusMulta.PENDENTE, status);

        // --- COM MULTA PENDENTE, O ALUNO NÃO PEGA OUTRO LIVRO ---
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, emprestar().getStatusCode());
    }

    // --- ALUNO NÃO REGISTRA EMPRÉSTIMO ---
    @Test
    void alunoNaoRegistraEmprestimo() {
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> resposta = api.post("registrarEmprestimo",
                Map.of("usuarioUid", aluno.usuarioUid(), "exemplarUid", exemplar), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
        Assertions.assertEquals(StatusExemplar.DISPONIVEL, statusDoExemplar());
    }

    // --- EMPRÉSTIMO SEM EXEMPLAR NEM CÓDIGO DE BARRAS É RECUSADO ---
    @Test
    void emprestimoSemInformarExemplarNemCodigoDeBarrasEhRecusado() {
        ResponseEntity<Map<String, Object>> resposta = api.post("registrarEmprestimo",
                Map.of("usuarioUid", aluno.usuarioUid()), tokenDoBibliotecario);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }
}
