package erp.uniaura.services.web.tcc;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusTcc;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.ProfessorCriado;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@TesteDeIntegracao
class TccIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoCoordenador;
    private AlunoCriado aluno;
    private ProfessorCriado orientador;
    private Long tccUid;

    // --- MONTA O CENÁRIO COM COORDENADOR, ALUNO, ORIENTADOR E UM TCC ABERTO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        orientador = cenario.criarProfessor();

        ResponseEntity<Map<String, Object>> resposta = api.post("abrirTcc", Map.of(
                "alunoUid", aluno.alunoUid(),
                "titulo", "Um estudo sobre testes automatizados",
                "professorOrientadorUid", orientador.professorUid(),
                "periodoLetivo", "2026/1"), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        tccUid = ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- CONSULTA O STATUS ATUAL DO TCC ---
    private StatusTcc statusDoTcc() {
        return cenario.consultar("select t.status from Tcc t where t.uid = ?1", StatusTcc.class, tccUid);
    }

    // --- CONVOCA UM PROFESSOR PARA A BANCA E DEVOLVE O UID DO MEMBRO ---
    private Long convocar(ProfessorCriado professor) {
        ResponseEntity<Map<String, Object>> resposta = api.post("convocarMembroDaBanca",
                Map.of("tccUid", tccUid, "professorUid", professor.professorUid()), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- LANÇA A NOTA DO MEMBRO DA BANCA COM O TOKEN INFORMADO ---
    private ResponseEntity<Map<String, Object>> lancarNotaDaBanca(Long membroUid, String nota, String tokenDoMembro) {
        return api.post("lancarNotaDaBanca", Map.of(
                "membroUid", membroUid,
                "nota", new BigDecimal(nota)), tokenDoMembro);
    }

    // --- AGENDA A DEFESA DO TCC PARA DAQUI A TRINTA DIAS ---
    private void agendarDefesa() {
        Assertions.assertEquals(HttpStatus.OK, api.post("agendarDefesaDoTcc",
                Map.of(
                        "uid", tccUid, "dataDefesa",
                        LocalDate.now().plusDays(30).toString()), tokenDoCoordenador).getStatusCode());
    }

    // --- TCC NASCE EM ANDAMENTO ---
    @Test
    void tccNasceEmAndamento() {
        Assertions.assertEquals(StatusTcc.EM_ANDAMENTO, statusDoTcc());
    }

    // --- AGENDAR A DEFESA MUDA PARA AGUARDANDO BANCA ---
    @Test
    void agendarADefesaMudaParaAguardandoBanca() {
        agendarDefesa();

        Assertions.assertEquals(StatusTcc.AGUARDANDO_BANCA, statusDoTcc());
    }

    // --- NÃO SE AGENDA A DEFESA DUAS VEZES ---
    @Test
    void naoSeAgendaADefesaDuasVezes() {
        agendarDefesa();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("agendarDefesaDoTcc",
                Map.of("uid", tccUid, "dataDefesa",
                        LocalDate.now().plusDays(40).toString()), tokenDoCoordenador).getStatusCode());
    }

    // --- MÉDIA DA BANCA ACIMA DE SEIS APROVA O TCC ---
    @Test
    void mediaDaBancaAcimaDeSeisAprovaOTcc() {
        ProfessorCriado primeiro = cenario.criarProfessor();
        ProfessorCriado segundo = cenario.criarProfessor();
        Long membroUm = convocar(primeiro);
        Long membroDois = convocar(segundo);

        agendarDefesa();

        Assertions.assertEquals(HttpStatus.OK, lancarNotaDaBanca(membroUm, "8.00", api.entrar(primeiro.email(),
                CriadorDeCenario.SENHA)).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, lancarNotaDaBanca(membroDois, "5.00", api.entrar(segundo.email(),
                CriadorDeCenario.SENHA)).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());

        BigDecimal notaFinal = cenario.consultar("select t.notaFinal from Tcc t where t.uid = ?1", BigDecimal.class, tccUid);

        Assertions.assertEquals(0, new BigDecimal("6.50").compareTo(notaFinal));
        Assertions.assertEquals(StatusTcc.APROVADO, statusDoTcc());
    }

    // --- MÉDIA DA BANCA ABAIXO DE SEIS REPROVA O TCC ---
    @Test
    void mediaDaBancaAbaixoDeSeisReprovaOTcc() {
        ProfessorCriado membro = cenario.criarProfessor();
        Long membroUid = convocar(membro);

        agendarDefesa();

        Assertions.assertEquals(HttpStatus.OK, lancarNotaDaBanca(membroUid, "5.99",
                api.entrar(membro.email(), CriadorDeCenario.SENHA)).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(StatusTcc.REPROVADO, statusDoTcc());
    }

    // --- MÉDIA EXATAMENTE SEIS APROVA ---
    @Test
    void mediaExatamenteSeisAprova() {
        ProfessorCriado membro = cenario.criarProfessor();
        Long membroUid = convocar(membro);

        agendarDefesa();
        lancarNotaDaBanca(membroUid, "6.00", api.entrar(membro.email(), CriadorDeCenario.SENHA));

        Assertions.assertEquals(HttpStatus.OK, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(StatusTcc.APROVADO, statusDoTcc());
    }

    // --- NÃO SE FINALIZA SEM NENHUMA NOTA DA BANCA ---
    @Test
    void naoSeFinalizaSemNenhumaNotaDaBanca() {
        convocar(cenario.criarProfessor());
        agendarDefesa();

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(StatusTcc.AGUARDANDO_BANCA, statusDoTcc());
    }

    // --- NÃO SE FINALIZA TCC QUE AINDA NÃO TEVE DEFESA AGENDADA ---
    @Test
    void naoSeFinalizaTccQueAindaNaoTeveDefesaAgendada() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(StatusTcc.EM_ANDAMENTO, statusDoTcc());
    }

    // --- TCC JÁ FINALIZADO NÃO PODE SER FINALIZADO DE NOVO ---
    @Test
    void tccJaFinalizadoNaoPodeSerFinalizadoDeNovo() {
        ProfessorCriado membro = cenario.criarProfessor();
        Long membroUid = convocar(membro);

        agendarDefesa();
        lancarNotaDaBanca(membroUid, "9.00", api.entrar(membro.email(), CriadorDeCenario.SENHA));

        Assertions.assertEquals(HttpStatus.OK, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("finalizarTcc", Map.of(
                "uid", tccUid), tokenDoCoordenador).getStatusCode());
    }

    // --- MESMO PROFESSOR NÃO COMPÕE A BANCA DUAS VEZES ---
    @Test
    void mesmoProfessorNaoCompoeABancaDuasVezes() {
        ProfessorCriado membro = cenario.criarProfessor();

        convocar(membro);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("convocarMembroDaBanca",
                Map.of("tccUid", tccUid, "professorUid", membro.professorUid()), tokenDoCoordenador).getStatusCode());
    }

    // --- PROFESSOR NÃO LANÇA A NOTA DE OUTRO MEMBRO DA BANCA ---
    @Test
    void professorNaoLancaANotaDeOutroMembroDaBanca() {
        ProfessorCriado dono = cenario.criarProfessor();
        ProfessorCriado intruso = cenario.criarProfessor();
        Long membroDoDono = convocar(dono);

        convocar(intruso);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                lancarNotaDaBanca(membroDoDono, "10.00", api.entrar(intruso.email(), CriadorDeCenario.SENHA)).getStatusCode());
    }

    // --- NOTA DA BANCA ACIMA DE DEZ É RECUSADA ---
    @Test
    void notaDaBancaAcimaDeDezEhRecusada() {
        ProfessorCriado membro = cenario.criarProfessor();
        Long membroUid = convocar(membro);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                lancarNotaDaBanca(membroUid, "10.50", api.entrar(membro.email(), CriadorDeCenario.SENHA)).getStatusCode());
    }

    // --- ALUNO NÃO ABRE TCC ---
    @Test
    void alunoNaoAbreTcc() {
        String tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> resposta = api.post("abrirTcc", Map.of(
                "alunoUid", aluno.alunoUid(),
                "titulo", "Tentativa de aluno",
                "professorOrientadorUid", orientador.professorUid(),
                "periodoLetivo", "2026/1"), tokenDoAluno);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    // --- COMPORTAMENTO ATUAL QUE A FASE 3.4 VAI MUDAR ---
    @Test
    void notaDaBancaAindaEAceitaAntesDaDefesaAgendada() {
        ProfessorCriado membro = cenario.criarProfessor();
        Long membroUid = convocar(membro);

        Assertions.assertEquals(HttpStatus.OK, lancarNotaDaBanca(membroUid, "7.00",
                api.entrar(membro.email(), CriadorDeCenario.SENHA)).getStatusCode());
    }

    // --- IDEM: O MESMO ALUNO PODE TER UM SEGUNDO TCC EM ANDAMENTO ---
    @Test
    void alunoAindaPodeTerDoisTccsEmAndamento() {
        ResponseEntity<Map<String, Object>> segundo = api.post("abrirTcc", Map.of(
                "alunoUid", aluno.alunoUid(),
                "titulo", "Um segundo trabalho do mesmo aluno",
                "professorOrientadorUid", orientador.professorUid(),
                "periodoLetivo", "2026/2"), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, segundo.getStatusCode());
    }
}
