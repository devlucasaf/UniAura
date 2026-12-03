package erp.uniaura.infra.security;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.suporte.ApiDeTeste;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@TesteDeIntegracao
class ConfiguracaoDeSegurancaIntegracaoTest {

    @Autowired
    private TestRestTemplate http;

    // --- A DOCUMENTAÇÃO DA API NÃO FICA DISPONÍVEL FORA DO PERFIL LOCAL ---
    @Test
    void documentacaoDaApiNaoEstaDisponivelForaDoPerfilLocal() {
        ResponseEntity<String> resposta = http.getForEntity("/v3/api-docs", String.class);

        Assertions.assertNotEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    // --- O SWAGGER UI NÃO FICA DISPONÍVEL FORA DO PERFIL LOCAL ---
    @Test
    void swaggerUiNaoEstaDisponivelForaDoPerfilLocal() {
        ResponseEntity<String> resposta = http.getForEntity("/swagger-ui.html", String.class);

        Assertions.assertNotEquals(HttpStatus.OK, resposta.getStatusCode());
    }

    // --- O MESMO CLIENTE CONSEGUE FALAR COM A API, ENTÃO OS 404 ACIMA SÃO DO SWAGGER DESLIGADO E NÃO DE UM TESTE QUEBRADO ---
    @Test
    void apiContinuaRespondendo() {
        ResponseEntity<java.util.Map<String, Object>> resposta = new ApiDeTeste(http).get("pesquisarEventosPublicos", null);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());
    }
}
