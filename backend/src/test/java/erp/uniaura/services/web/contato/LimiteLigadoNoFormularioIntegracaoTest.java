package erp.uniaura.services.web.contato;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.suporte.CriadorDeCenario;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

@TesteDeIntegracao
class LimiteLigadoNoFormularioIntegracaoTest {

    private static final int LIMITE_POR_IP_NA_HORA = 5;

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    @Autowired
    private LimitarRequisicoesComponent limitarRequisicoesComponent;

    private ApiDeTeste api;

    // --- PREPARA A API, LIGA O LIMITE E LIMPA OS REGISTROS DE REQUISIÇÃO ---
    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);

        definirLimiteAtivo(true);

        cenario.limparRegistrosDeRequisicao("registrarMensagemDeContato|%");
    }

    // --- SEMPRE DESLIGA DE NOVO, MESMO QUANDO O TESTE FALHA ---
    @AfterEach
    void desligarOLimite() {
        definirLimiteAtivo(false);
    }

    // --- LIGA OU DESLIGA O LIMITE DIRETO NO COMPONENTE REAL ---
    private void definirLimiteAtivo(boolean ativo) {
        Object alvo = AopTestUtils.getUltimateTargetObject(limitarRequisicoesComponent);

        ReflectionTestUtils.setField(alvo, "ativo", ativo);
    }

    // --- ENVIA UMA MENSAGEM VÁLIDA PARA O FORMULÁRIO DE CONTATO ---
    private ResponseEntity<Map<String, Object>> enviarMensagem() {
        return api.post("registrarMensagemDeContato", Map.of(
                "nome", "Maria da Silva",
                "email", "maria@exemplo.com",
                "assunto", "FINANCEIRO",
                "mensagem", "Gostaria de negociar a mensalidade de março."), null);
    }

    // --- AS CINCO PRIMEIRAS PASSAM E AS SEGUINTES RECEBEM 429 ---
    @Test
    void asCincoPrimeirasPassamEAsSeguintesRecebem429() {
        for (int i = 0; i < LIMITE_POR_IP_NA_HORA; i++) {
            Assertions.assertEquals(HttpStatus.OK, enviarMensagem().getStatusCode(), "a mensagem " + (i + 1) + " devia passar");
        }

        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, enviarMensagem().getStatusCode());
        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, enviarMensagem().getStatusCode());
    }

    // --- O LIMITE É POR FUNCIONALIDADE ---
    @Test
    void oLimiteEhPorFuncionalidade() {
        for (int i = 0; i < LIMITE_POR_IP_NA_HORA; i++) {
            enviarMensagem();
        }

        Assertions.assertEquals(HttpStatus.OK, api.get("pesquisarEventosPublicos", null).getStatusCode());
    }

    // --- O TESTE DE SESSÃO E O DE AUTENTICAÇÃO NÃO PASSAM POR ESTE LIMITE, MAS O LOGIN CONTINUA FUNCIONANDO COM O LIMITE LIGADO ---
    @Test
    void loginContinuaFuncionandoComOLimiteLigado() {
        CriadorDeCenario.UsuarioCriado usuario = cenario.criarUsuario(erp.uniaura.persistence.entities.TipoUsuario.ALUNO);

        Assertions.assertEquals(HttpStatus.OK, api.post("autenticarUsuario",
                Map.of("email", usuario.email(), "senha", CriadorDeCenario.SENHA), null).getStatusCode());
    }
}
