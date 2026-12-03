package erp.uniaura.services.web.biblioteca;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.persistence.entities.StatusReserva;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// --- FASE 3.1: REGRAS DA BIBLIOTECA (RESERVA, RENOVAÇÃO, FILA, EXEMPLAR, CONFIGURAÇÃO, MULTAS) ---
@TesteDeIntegracao
class BibliotecaRegrasIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoBibliotecario;
    private Long exemplarUid;
    private Long livroUid;

    // --- UM LIVRO COM UM EXEMPLAR DISPONÍVEL E UM BIBLIOTECÁRIO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoBibliotecario = api.entrar(cenario.criarUsuario(TipoUsuario.BIBLIOTECARIO).email(), CriadorDeCenario.SENHA);
        exemplarUid = cenario.criarExemplarDisponivel();
        livroUid = cenario.consultar("select e.livro.uid from Exemplar e where e.uid = ?1", Long.class, exemplarUid);
    }

    private String tokenDe(AlunoCriado aluno) {
        return api.entrar(aluno.email(), CriadorDeCenario.SENHA);
    }

    private ResponseEntity<Map<String, Object>> emprestar(Long exemplar, AlunoCriado aluno) {
        return api.post("registrarEmprestimo", Map.of("usuarioUid", aluno.usuarioUid(), "exemplarUid", exemplar), tokenDoBibliotecario);
    }

    private Long emprestarComSucesso(Long exemplar, AlunoCriado aluno) {
        ResponseEntity<Map<String, Object>> resposta = emprestar(exemplar, aluno);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    private HttpStatus devolver(Long emprestimoUid) {
        return HttpStatus.valueOf(api.post("devolverEmprestimo", Map.of("uid", emprestimoUid), tokenDoBibliotecario).getStatusCode().value());
    }

    private HttpStatus reservar(AlunoCriado aluno) {
        return HttpStatus.valueOf(api.post("reservarLivro", Map.of("livroUid", livroUid), tokenDe(aluno)).getStatusCode().value());
    }

    private Long reservaDe(AlunoCriado aluno) {
        return cenario.consultar("select r.uid from Reserva r where r.livro.uid = ?1 and r.usuario.uid = ?2 order by r.id desc", Long.class,
                livroUid, aluno.usuarioUid());
    }

    private StatusExemplar statusDoExemplar(Long uid) {
        return cenario.consultar("select e.status from Exemplar e where e.uid = ?1", StatusExemplar.class, uid);
    }

    private StatusReserva statusDaReserva(Long uid) {
        return cenario.consultar("select r.status from Reserva r where r.uid = ?1", StatusReserva.class, uid);
    }

    private Object prazoDaReserva(Long uid) {
        return cenario.consultar("select r.prazoRetirada from Reserva r where r.uid = ?1", LocalDateTime.class, uid);
    }

    // =============== 3.1.1 RESERVA IMPOSSÍVEL DE RETIRAR ===============

    @Test
    void exemplarReservadoPodeSerRetiradoPeloTitularDaReservaEPorMaisNinguem() {
        AlunoCriado quemTem = cenario.criarAluno();
        AlunoCriado titular = cenario.criarAluno();
        AlunoCriado intruso = cenario.criarAluno();

        Long emprestimo = emprestarComSucesso(exemplarUid, quemTem);

        Assertions.assertEquals(HttpStatus.OK, reservar(titular));
        Assertions.assertEquals(HttpStatus.OK, devolver(emprestimo));
        Assertions.assertEquals(StatusExemplar.RESERVADO, statusDoExemplar(exemplarUid), "com fila, o exemplar fica reservado ao primeiro");

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, emprestar(exemplarUid, intruso).getStatusCode(),
                "o exemplar reservado não sai para quem não é o titular");

        Assertions.assertEquals(HttpStatus.OK, emprestar(exemplarUid, titular).getStatusCode(), "o titular consegue retirar o exemplar reservado para ele");
        Assertions.assertEquals(StatusExemplar.EMPRESTADO, statusDoExemplar(exemplarUid));
        Assertions.assertEquals(StatusReserva.ATENDIDA, statusDaReserva(reservaDe(titular)));
    }

    // =============== 3.1.2 RENOVAÇÃO DE EMPRÉSTIMO ATRASADO ===============

    @Test
    void emprestimoAtrasadoNaoPodeSerRenovado() {
        AlunoCriado aluno = cenario.criarAluno();
        Long emprestimo = emprestarComSucesso(exemplarUid, aluno);

        cenario.atrasarEmprestimo(emprestimo, 5);

        LocalDateTime previstoAntes = cenario.consultar("select e.dataDevolucaoPrevista from Emprestimo e where e.uid = ?1", LocalDateTime.class, emprestimo);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("renovarEmprestimo", Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode(),
                "renovar um empréstimo atrasado apagaria a multa que ele já devia");
        Assertions.assertEquals(previstoAntes,
                cenario.consultar("select e.dataDevolucaoPrevista from Emprestimo e where e.uid = ?1", LocalDateTime.class, emprestimo));
    }

    @Test
    void emprestimoNoPrazoContinuaPodendoSerRenovado() {
        Long emprestimo = emprestarComSucesso(exemplarUid, cenario.criarAluno());

        Assertions.assertEquals(HttpStatus.OK, api.post("renovarEmprestimo", Map.of("uid", emprestimo), tokenDoBibliotecario).getStatusCode());
    }

    // =============== 3.1.3 CANCELAMENTO DE RESERVA ===============

    @Test
    void soReservaAguardandoPodeSerCancelada() {
        AlunoCriado quemTem = cenario.criarAluno();
        AlunoCriado titular = cenario.criarAluno();

        emprestarComSucesso(exemplarUid, quemTem);
        reservar(titular);

        Long reserva = reservaDe(titular);

        Assertions.assertEquals(HttpStatus.OK, api.post("cancelarReserva", Map.of("uid", reserva), tokenDe(titular)).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("cancelarReserva", Map.of("uid", reserva), tokenDe(titular)).getStatusCode(),
                "uma reserva já cancelada não é cancelada de novo");
    }

    @Test
    void reservaAtendidaNaoPodeSerCancelada() {
        AlunoCriado quemTem = cenario.criarAluno();
        AlunoCriado titular = cenario.criarAluno();
        Long emprestimo = emprestarComSucesso(exemplarUid, quemTem);

        reservar(titular);
        devolver(emprestimo);
        emprestar(exemplarUid, titular);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("cancelarReserva", Map.of("uid", reservaDe(titular)), tokenDe(titular)).getStatusCode());
    }

    @Test
    void cancelarAReservaDoTitularPassaOExemplarAoProximoEDepoisLibera() {
        AlunoCriado quemTem = cenario.criarAluno();
        AlunoCriado primeiro = cenario.criarAluno();
        AlunoCriado segundo = cenario.criarAluno();
        Long emprestimo = emprestarComSucesso(exemplarUid, quemTem);

        reservar(primeiro);
        reservar(segundo);
        devolver(emprestimo);

        Assertions.assertNotNull(prazoDaReserva(reservaDe(primeiro)));
        Assertions.assertNull(prazoDaReserva(reservaDe(segundo)));

        api.post("cancelarReserva", Map.of("uid", reservaDe(primeiro)), tokenDe(primeiro));

        Assertions.assertEquals(StatusExemplar.RESERVADO, statusDoExemplar(exemplarUid), "o exemplar segue reservado, agora para o segundo");
        Assertions.assertNotNull(prazoDaReserva(reservaDe(segundo)), "o segundo ganha o prazo de retirada");

        api.post("cancelarReserva", Map.of("uid", reservaDe(segundo)), tokenDe(segundo));

        Assertions.assertEquals(StatusExemplar.DISPONIVEL, statusDoExemplar(exemplarUid), "sem ninguém na fila, o exemplar é liberado");
    }

    // =============== 3.1.4 ALTERAÇÃO DE EXEMPLAR ===============

    @Test
    void exemplarComEmprestimoAtivoNaoMudaDeStatus() {
        emprestarComSucesso(exemplarUid, cenario.criarAluno());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                api.post("alterarExemplar", Map.of("uid", exemplarUid, "status", "MANUTENCAO"), tokenDoBibliotecario).getStatusCode());
        Assertions.assertEquals(StatusExemplar.EMPRESTADO, statusDoExemplar(exemplarUid));
    }

    @Test
    void localizacaoNaoEhApagadaQuandoOCampoNaoVem() {
        Assertions.assertEquals(HttpStatus.OK,
                api.post("alterarExemplar", Map.of("uid", exemplarUid, "localizacao", "Estante A, prateleira 3"), tokenDoBibliotecario).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK,
                api.post("alterarExemplar", Map.of("uid", exemplarUid, "status", "MANUTENCAO"), tokenDoBibliotecario).getStatusCode());

        Assertions.assertEquals("Estante A, prateleira 3",
                cenario.consultar("select e.localizacao from Exemplar e where e.uid = ?1", String.class, exemplarUid));
    }

    // =============== 3.1.5 FILA: PULAR QUEM JÁ TEM EXEMPLAR RESERVADO ===============

    @Test
    void doisExemplaresDevolvidosAtendemDuasPessoasDiferentesDaFila() {
        AlunoCriado a = cenario.criarAluno();
        AlunoCriado b = cenario.criarAluno();
        AlunoCriado c = cenario.criarAluno();
        AlunoCriado d = cenario.criarAluno();

        ResponseEntity<Map<String, Object>> segundo = api.post("cadastrarExemplar", Map.of("livroUid", livroUid), tokenDoBibliotecario);

        Assertions.assertEquals(HttpStatus.OK, segundo.getStatusCode());

        Long segundoExemplar = ((Number) segundo.getBody().get("uid")).longValue();
        Long emprestimoA = emprestarComSucesso(exemplarUid, a);
        Long emprestimoB = emprestarComSucesso(segundoExemplar, b);

        reservar(c);
        reservar(d);

        devolver(emprestimoA);
        devolver(emprestimoB);

        Assertions.assertNotNull(prazoDaReserva(reservaDe(c)), "o primeiro exemplar vai para o primeiro da fila");
        Assertions.assertNotNull(prazoDaReserva(reservaDe(d)), "o segundo exemplar vai para o SEGUNDO da fila, e não para o primeiro de novo");
    }

    // =============== 3.1.6 CACHE DA CONFIGURAÇÃO ===============

    @Test
    void configuracaoAlteradaApareceNaProximaConsulta() {
        ResponseEntity<Map<String, Object>> original = api.get("consultarConfiguracaoDaBiblioteca", tokenDoBibliotecario);

        Assertions.assertEquals(HttpStatus.OK, original.getStatusCode());

        Map<String, Object> corpoOriginal = Map.of(
                "prazoEmprestimoAluno", original.getBody().get("prazoEmprestimoAluno"),
                "prazoEmprestimoProfessor", original.getBody().get("prazoEmprestimoProfessor"),
                "maximosEmprestimosSimultaneos", original.getBody().get("maximosEmprestimosSimultaneos"),
                "maximasRenovacoes", original.getBody().get("maximasRenovacoes"),
                "valorMultaDia", original.getBody().get("valorMultaDia"));

        try {
            Assertions.assertEquals(HttpStatus.OK, api.post("alterarConfiguracaoDaBiblioteca", Map.of(
                    "prazoEmprestimoAluno", 11,
                    "prazoEmprestimoProfessor", original.getBody().get("prazoEmprestimoProfessor"),
                    "maximosEmprestimosSimultaneos", original.getBody().get("maximosEmprestimosSimultaneos"),
                    "maximasRenovacoes", original.getBody().get("maximasRenovacoes"),
                    "valorMultaDia", original.getBody().get("valorMultaDia")), tokenDoBibliotecario).getStatusCode());

            Assertions.assertEquals(11, ((Number) api.get("consultarConfiguracaoDaBiblioteca", tokenDoBibliotecario).getBody().get("prazoEmprestimoAluno")).intValue(),
                    "a consulta não pode devolver a configuração velha depois de alterada");
        } finally {
            api.post("alterarConfiguracaoDaBiblioteca", corpoOriginal, tokenDoBibliotecario);
        }
    }

    // =============== 3.1.7 MULTAS SEM FILTRO ===============

    @Test
    void pesquisarMultasSemStatusTrazTodas() {
        AlunoCriado pagante = cenario.criarAluno();
        AlunoCriado devedor = cenario.criarAluno();
        Long segundoExemplar = cenario.criarExemplarDisponivel();

        Long emprestimoPago = emprestarComSucesso(exemplarUid, pagante);
        Long emprestimoPendente = emprestarComSucesso(segundoExemplar, devedor);

        cenario.atrasarEmprestimo(emprestimoPago, 3);
        cenario.atrasarEmprestimo(emprestimoPendente, 3);
        devolver(emprestimoPago);
        devolver(emprestimoPendente);

        Long multaPaga = cenario.consultar("select m.uid from Multa m where m.emprestimo.uid = ?1", Long.class, emprestimoPago);
        Long multaPendente = cenario.consultar("select m.uid from Multa m where m.emprestimo.uid = ?1", Long.class, emprestimoPendente);

        Assertions.assertEquals(HttpStatus.OK, api.post("pagarMulta", Map.of("uid", multaPaga), tokenDoBibliotecario).getStatusCode());

        ResponseEntity<Map<String, Object>> todas = api.get("pesquisarMultas", Map.of("qtd", 50), tokenDoBibliotecario);
        List<?> lista = (List<?>) todas.getBody().get("lista");

        Assertions.assertTrue(lista.stream().anyMatch(item -> multaPaga.equals(numero(item))), "a multa paga tem que aparecer sem filtro de status");
        Assertions.assertTrue(lista.stream().anyMatch(item -> multaPendente.equals(numero(item))), "a multa pendente também");
    }

    private Long numero(Object item) {
        return ((Number) ((Map<?, ?>) item).get("uid")).longValue();
    }

    // =============== 3.1.8 RESERVAR LIVRO QUE O PRÓPRIO USUÁRIO TEM EMPRESTADO ===============

    @Test
    void naoSeReservaOLivroQueSeTemEmprestado() {
        AlunoCriado aluno = cenario.criarAluno();

        emprestarComSucesso(exemplarUid, aluno);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, reservar(aluno),
                "reservar o livro que já está com você só ocuparia a fila de quem espera");
    }

    @Test
    void valorDaMultaPorDiaEhUsadoNaMultaGerada() {
        AlunoCriado aluno = cenario.criarAluno();
        Long emprestimo = emprestarComSucesso(exemplarUid, aluno);

        cenario.atrasarEmprestimo(emprestimo, 2);
        devolver(emprestimo);

        BigDecimal valor = cenario.consultar("select m.valor from Multa m where m.emprestimo.uid = ?1", BigDecimal.class, emprestimo);

        Assertions.assertTrue(valor.signum() > 0);
    }
}
