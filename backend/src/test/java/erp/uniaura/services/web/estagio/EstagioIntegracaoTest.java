package erp.uniaura.services.web.estagio;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.StatusEstagio;
import erp.uniaura.persistence.entities.StatusRelatorioEstagio;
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

import java.time.LocalDate;
import java.util.Map;

@TesteDeIntegracao
class EstagioIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private String tokenDoCoordenador;
    private AlunoCriado aluno;
    private String tokenDoAluno;
    private Long estagioUid;

    // --- MONTA O CENÁRIO COM COORDENADOR, ALUNO E UM ESTÁGIO ABERTO ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        tokenDoCoordenador = api.entrar(cenario.criarUsuario(TipoUsuario.COORDENADOR).email(), CriadorDeCenario.SENHA);
        aluno = cenario.criarAluno();
        tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);

        ResponseEntity<Map<String, Object>> resposta = api.post("abrirEstagio", Map.of(
                "alunoUid", aluno.alunoUid(),
                "empresaConcedente", "Empresa de Teste Ltda",
                "supervisorEmpresa", "Supervisor de Teste",
                "dataInicio", LocalDate.now().minusDays(10).toString(),
                "dataFimPrevista", LocalDate.now().plusMonths(6).toString(),
                "cargaHorariaTotal", 300), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        estagioUid = ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- CONSULTA O STATUS ATUAL DO ESTÁGIO ---
    private StatusEstagio statusDoEstagio() {
        return cenario.consultar("select e.status from Estagio e where e.uid = ?1", StatusEstagio.class, estagioUid);
    }

    // --- CONSULTA AS HORAS CUMPRIDAS DO ESTÁGIO ---
    private Integer horasCumpridas() {
        return cenario.consultar("select e.cargaHorariaCumprida from Estagio e where e.uid = ?1", Integer.class, estagioUid);
    }

    // --- ENVIA UM RELATÓRIO DE ESTÁGIO COM O TOKEN INFORMADO ---
    private ResponseEntity<Map<String, Object>> enviarRelatorio(String periodo, int horas, String token) {
        return api.postMultipart("enviarRelatorioDeEstagio", Map.of(
                "estagioUid", estagioUid,
                "periodoReferencia", periodo,
                "horasRegistradas", horas,
                "descricaoAtividades", "Atividades de teste do período " + periodo), token);
    }

    // --- ENVIA O RELATÓRIO E DEVOLVE O UID DO RELATÓRIO ---
    private Long enviarRelatorioComSucesso(String periodo, int horas) {
        ResponseEntity<Map<String, Object>> resposta = enviarRelatorio(periodo, horas, tokenDoAluno);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return ((Number) resposta.getBody().get("uid")).longValue();
    }

    // --- ANALISA O RELATÓRIO COM O STATUS INFORMADO ---
    private ResponseEntity<Map<String, Object>> analisar(Long relatorioUid, String status) {
        return api.post("analisarRelatorioDeEstagio", Map.of("relatorioUid",
                relatorioUid, "status", status), tokenDoCoordenador);
    }

    // --- ESTÁGIO NASCE EM ANDAMENTO COM ZERO HORAS CUMPRIDAS ---
    @Test
    void estagioNasceEmAndamentoComZeroHorasCumpridas() {
        Assertions.assertEquals(StatusEstagio.EM_ANDAMENTO, statusDoEstagio());
        Assertions.assertEquals(0, horasCumpridas());
    }

    // --- FIM PREVISTO ANTERIOR AO INÍCIO É RECUSADO ---
    @Test
    void fimPrevistoAnteriorAoInicioEhRecusado() {
        ResponseEntity<Map<String, Object>> resposta = api.post("abrirEstagio", Map.of(
                "alunoUid", aluno.alunoUid(),
                "empresaConcedente", "Outra Empresa",
                "supervisorEmpresa", "Supervisor",
                "dataInicio", LocalDate.now().toString(),
                "dataFimPrevista", LocalDate.now().minusDays(1).toString(),
                "cargaHorariaTotal", 100), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resposta.getStatusCode());
    }

    // --- RELATÓRIO APROVADO SOMA AS HORAS AO ESTÁGIO ---
    @Test
    void relatorioAprovadoSomaAsHorasAoEstagio() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.OK, analisar(relatorio, "APROVADO").getStatusCode());
        Assertions.assertEquals(40, horasCumpridas());

        Long segundo = enviarRelatorioComSucesso("2026-04", 60);

        Assertions.assertEquals(HttpStatus.OK, analisar(segundo, "APROVADO").getStatusCode());
        Assertions.assertEquals(100, horasCumpridas());
    }

    // --- RELATÓRIO REJEITADO NÃO SOMA HORAS ---
    @Test
    void relatorioRejeitadoNaoSomaHoras() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.OK, analisar(relatorio, "REJEITADO").getStatusCode());
        Assertions.assertEquals(0, horasCumpridas());

        StatusRelatorioEstagio status = cenario.consultar("select r.status from RelatorioEstagio r where r.uid = ?1",
                StatusRelatorioEstagio.class, relatorio);

        Assertions.assertEquals(StatusRelatorioEstagio.REJEITADO, status);
    }

    // --- RELATÓRIO JÁ ANALISADO NÃO PODE SER ANALISADO DE NOVO ---
    @Test
    void relatorioJaAnalisadoNaoPodeSerAnalisadoDeNovo() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.OK, analisar(relatorio, "APROVADO").getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, analisar(relatorio, "APROVADO").getStatusCode());
        Assertions.assertEquals(40, horasCumpridas());
    }

    // --- ANÁLISE NÃO ACEITA PENDENTE COMO RESULTADO ---
    @Test
    void analiseNaoAceitaPendenteComoResultado() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, analisar(relatorio, "PENDENTE").getStatusCode());
    }

    // --- NÃO HÁ DOIS RELATÓRIOS PARA O MESMO PERÍODO ---
    @Test
    void naoHaDoisRelatoriosParaOMesmoPeriodo() {
        enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                enviarRelatorio("2026-03", 20, tokenDoAluno).getStatusCode());
    }

    // --- ALUNO NÃO ENVIA RELATÓRIO DO ESTÁGIO DE OUTRO ALUNO ---
    @Test
    void alunoNaoEnviaRelatorioDoEstagioDeOutroAluno() {
        AlunoCriado outro = cenario.criarAluno();
        String tokenDoOutro = api.entrar(outro.email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY,
                enviarRelatorio("2026-03", 40, tokenDoOutro).getStatusCode());
    }

    // --- ALUNO NÃO ANALISA O RELATÓRIO DO ESTÁGIO DE OUTRO ---
    @Test
    void alunoNaoAnalisaORelatorioDoPrimeiroDeOutro() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 40);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, api.post("analisarRelatorioDeEstagio",
                Map.of("relatorioUid", relatorio, "status", "APROVADO"), tokenDoAluno).getStatusCode());
        Assertions.assertEquals(0, horasCumpridas());
    }

    // --- ESTÁGIO ENCERRADO NÃO RECEBE RELATÓRIO NEM ENCERRA DE NOVO ---
    @Test
    void estagioEncerradoNaoRecebeRelatorioNemEncerraDeNovo() {
        Assertions.assertEquals(HttpStatus.OK, api.post("encerrarEstagio",
                Map.of("uid", estagioUid, "status", "CONCLUIDO", "dataFimEfetiva",
                        LocalDate.now().toString()), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(StatusEstagio.CONCLUIDO, statusDoEstagio());

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarRelatorio("2026-03", 40, tokenDoAluno).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("encerrarEstagio",
                Map.of("uid", estagioUid, "status", "CANCELADO", "dataFimEfetiva",
                        LocalDate.now().toString()), tokenDoCoordenador).getStatusCode());
    }

    // --- ENCERRAR NÃO ACEITA EM ANDAMENTO COMO RESULTADO ---
    @Test
    void encerrarNaoAceitaEmAndamentoComoResultado() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, api.post("encerrarEstagio",
                Map.of("uid", estagioUid, "status", "EM_ANDAMENTO", "dataFimEfetiva",
                        LocalDate.now().toString()), tokenDoCoordenador).getStatusCode());
    }

    // --- COMPORTAMENTO ATUAL QUE A FASE 3.4 VAI MUDAR: NADA LIMITA AS HORAS A cargaHorariaTotal, ENTÃO O CUMPRIDO PODE PASSAR DE 300 ---
    @Test
    void horasAprovadasAindaPodemUltrapassarACargaTotalDoEstagio() {
        Long relatorio = enviarRelatorioComSucesso("2026-03", 500);

        Assertions.assertEquals(HttpStatus.OK, analisar(relatorio, "APROVADO").getStatusCode());
        Assertions.assertEquals(500, horasCumpridas());
    }

    // --- IDEM: ENCERRAR COMO CONCLUÍDO NÃO EXIGE QUE A CARGA HORÁRIA TENHA SIDO CUMPRIDA (AQUI, 0 DE 300 HORAS) ---
    @Test
    void estagioPodeSerConcluidoSemCumprirAsHoras() {
        Assertions.assertEquals(HttpStatus.OK, api.post("encerrarEstagio",
                Map.of("uid", estagioUid, "status", "CONCLUIDO", "dataFimEfetiva",
                        LocalDate.now().toString()), tokenDoCoordenador).getStatusCode());
        Assertions.assertEquals(0, horasCumpridas());
    }

    // --- IDEM: O MESMO ALUNO PODE TER DOIS ESTÁGIOS EM ANDAMENTO ---
    @Test
    void alunoAindaPodeTerDoisEstagiosEmAndamento() {
        ResponseEntity<Map<String, Object>> segundo = api.post("abrirEstagio", Map.of(
                "alunoUid", aluno.alunoUid(),
                "empresaConcedente", "Segunda Empresa",
                "supervisorEmpresa", "Supervisor",
                "dataInicio", LocalDate.now().toString(),
                "dataFimPrevista", LocalDate.now().plusMonths(3).toString(),
                "cargaHorariaTotal", 100), tokenDoCoordenador);

        Assertions.assertEquals(HttpStatus.OK, segundo.getStatusCode());
    }
}
