package erp.uniaura.services.web.autenticacao;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.UsuarioCriado;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@TesteDeIntegracao
class LimiteDeLoginIntegracaoTest {

    private static final int MAX_TENTATIVAS = 5;

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private UsuarioCriado usuario;

    // --- CRIA A API E UM USUÁRIO ALUNO ANTES DE CADA TESTE ---
    @BeforeEach
    void preparar() {
        api = new ApiDeTeste(http);
        usuario = cenario.criarUsuario(TipoUsuario.ALUNO);
    }

    // --- O LIMITE VALE POR 15 MINUTOS NO BANCO ---
    @AfterEach
    void limpar() {
        cenario.limparRegistrosDeRequisicao("login|" + usuario.email().toLowerCase(Locale.ROOT));
    }

    // --- TENTA AUTENTICAR COM O E-MAIL E A SENHA INFORMADOS ---
    private HttpStatus entrar(String email, String senha) {
        return HttpStatus.valueOf(api.post("autenticarUsuario", Map.of(
                "email", email, "senha", senha), null)
                .getStatusCode()
                .value());
    }

    // --- TENTA AUTENTICAR COM A SENHA ERRADA ---
    private HttpStatus errar() {
        return entrar(usuario.email(), "SenhaErrada@999");
    }

    // --- TENTA AUTENTICAR COM A SENHA CORRETA ---
    private HttpStatus acertar() {
        return entrar(usuario.email(), CriadorDeCenario.SENHA);
    }

    // --- DEPOIS DE CINCO TENTATIVAS BLOQUEIA ATÉ COM A SENHA CERTA ---
    @Test
    void depoisDeCincoTentativasBloqueiaAteComASenhaCerta() {
        for (int i = 0; i < MAX_TENTATIVAS; i++) {
            Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, errar(),
                    "a tentativa " + (i + 1) + " ainda chega a conferir a senha");
        }

        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, errar());
        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, acertar(), "bloqueado é bloqueado, mesmo com a senha certa");
    }

    // --- LOGIN CERTO ZERA AS TENTATIVAS ANTERIORES ---
    @Test
    void loginCertoZeraAsTentativasAnteriores() {
        for (int i = 0; i < MAX_TENTATIVAS - 1; i++) {
            errar();
        }

        Assertions.assertEquals(HttpStatus.OK, acertar());

        for (int i = 0; i < MAX_TENTATIVAS - 1; i++) {
            Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, errar());
        }

        Assertions.assertEquals(HttpStatus.OK, acertar());
    }

    // --- O E-MAIL COM ESPAÇOS NEM CHEGA AO LIMITE ---
    @Test
    void variacaoDeCaixaNoEmailNaoContornaOLimite() {
        String emMaiusculas = usuario.email().toUpperCase(Locale.ROOT);
        String comoCriado = usuario.email();

        entrar(emMaiusculas, "SenhaErrada@999");
        entrar(comoCriado, "SenhaErrada@999");
        entrar(emMaiusculas, "SenhaErrada@999");
        entrar(comoCriado, "SenhaErrada@999");
        entrar(emMaiusculas, "SenhaErrada@999");

        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, errar());
        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, entrar(emMaiusculas, CriadorDeCenario.SENHA));
    }

    // --- USUÁRIO INATIVO TAMBÉM CONTA TENTATIVAS ---
    @Test
    void usuarioInativoTambemConta() {
        cenario.desativarUsuario(usuario.uid());

        for (int i = 0; i < MAX_TENTATIVAS; i++) {
            Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, acertar());
        }

        Assertions.assertEquals(HttpStatus.TOO_MANY_REQUESTS, acertar());
    }

    // --- TENTATIVAS PARALELAS NÃO ULTRAPASSAM O LIMITE ---
    @Test
    void tentativasParalelasNaoUltrapassamOLimite() throws Exception {
        int paralelas = 12;
        ExecutorService pool = Executors.newFixedThreadPool(paralelas);
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<HttpStatus>> resultados = new ArrayList<>();

        try {
            for (int i = 0; i < paralelas; i++) {
                resultados.add(pool.submit(() -> {
                    largada.await();

                    return errar();
                }));
            }

            largada.countDown();

            int conferiramASenha = 0;
            int bloqueadas = 0;

            for (Future<HttpStatus> resultado : resultados) {
                HttpStatus status = resultado.get();

                if (status == HttpStatus.UNPROCESSABLE_ENTITY) {
                    conferiramASenha++;
                }

                if (status == HttpStatus.TOO_MANY_REQUESTS) {
                    bloqueadas++;
                }
            }

            Assertions.assertEquals(MAX_TENTATIVAS, conferiramASenha, "só as 5 primeiras podem chegar a conferir a senha");
            Assertions.assertEquals(paralelas - MAX_TENTATIVAS, bloqueadas);
        } finally {
            pool.shutdownNow();
        }
    }
}
