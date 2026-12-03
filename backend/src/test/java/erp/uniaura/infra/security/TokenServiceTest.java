package erp.uniaura.infra.security;

import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;

class TokenServiceTest {

    private static final String SEGREDO = "segredo-somente-para-testes-automatizados-0123456789";
    private static final String EMISSOR = "uniaura-teste";

    private TokenService tokenService;
    private Usuario usuario;

    // --- CONFIGURA O SERVIÇO E UM USUÁRIO DE TESTE ANTES DE CADA TESTE ---
    @BeforeEach
    void preparar() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "segredo", SEGREDO);
        ReflectionTestUtils.setField(tokenService, "emissor", EMISSOR);
        ReflectionTestUtils.setField(tokenService, "minutosExpiracao", 30L);
        ReflectionTestUtils.setField(tokenService, "minutosExpiracaoRenovacao", 600L);

        usuario = new Usuario();
        usuario.setId(7L);
        usuario.setUid(5_400_000_000_000_007L);
        usuario.setEmail("aluno@uniaura.edu.br");
        usuario.setRole(TipoUsuario.ALUNO);
    }

    // --- O ACCESS TOKEN LEVA UID E PERFIL, SEM ID SEQUENCIAL E SEM E-MAIL ---
    @Test
    void accessTokenTrazUidPerfilENaoOIdSequencialNemOEmail() {
        String token = tokenService.gerarToken(usuario);

        DecodedJWT decodificado = JWT.decode(token);

        Assertions.assertEquals("5400000000000007", decodificado.getSubject());
        Assertions.assertEquals("access", decodificado.getClaim("type").asString());
        Assertions.assertEquals("5400000000000007", decodificado.getClaim("user_id").asString());
        Assertions.assertFalse(token.length() > 0 && new String(
                java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1])).contains("aluno@uniaura"),
                "o e-mail não pode estar no payload do token");
        Assertions.assertEquals("ROLE_ALUNO", decodificado.getClaim("roles").asList(String.class).get(0));
    }

    // --- VALIDAR O ACCESS TOKEN DEVOLVE O SUBJECT (UID) ---
    @Test
    void validarTokenDevolveOSubjectDoAccessToken() {
        String token = tokenService.gerarToken(usuario);

        Assertions.assertEquals("5400000000000007", tokenService.validarToken(token));
    }

    // --- REFRESH TOKEN NÃO SERVE COMO ACCESS TOKEN ---
    @Test
    void refreshTokenNaoServeComoAccessToken() {
        String refresh = tokenService.emitirRefreshToken(usuario).token();

        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarToken(refresh));
    }

    // --- ACCESS TOKEN NÃO SERVE COMO REFRESH TOKEN ---
    @Test
    void accessTokenNaoServeComoRefreshToken() {
        String acesso = tokenService.gerarToken(usuario);

        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarRefreshToken(acesso));
    }

    // --- TOKEN ASSINADO COM OUTRO SEGREDO É RECUSADO ---
    @Test
    void tokenAssinadoComOutroSegredoEhRecusado() {
        TokenService outro = new TokenService();
        ReflectionTestUtils.setField(outro, "segredo", "outro-segredo-completamente-diferente-0123456789");
        ReflectionTestUtils.setField(outro, "emissor", EMISSOR);
        ReflectionTestUtils.setField(outro, "minutosExpiracao", 30L);
        ReflectionTestUtils.setField(outro, "minutosExpiracaoRenovacao", 600L);

        String forjado = outro.gerarToken(usuario);

        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarToken(forjado));
    }

    // --- TOKEN DE OUTRO EMISSOR É RECUSADO ---
    @Test
    void tokenDeOutroEmissorEhRecusado() {
        TokenService outro = new TokenService();
        ReflectionTestUtils.setField(outro, "segredo", SEGREDO);
        ReflectionTestUtils.setField(outro, "emissor", "outro-emissor");
        ReflectionTestUtils.setField(outro, "minutosExpiracao", 30L);
        ReflectionTestUtils.setField(outro, "minutosExpiracaoRenovacao", 600L);

        String deOutroEmissor = outro.gerarToken(usuario);

        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarToken(deOutroEmissor));
    }

    // --- TOKEN EXPIRADO É RECUSADO ---
    @Test
    void tokenExpiradoEhRecusado() {
        ReflectionTestUtils.setField(tokenService, "minutosExpiracao", -5L);

        String expirado = tokenService.gerarToken(usuario);

        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarToken(expirado));
    }

    // --- TEXTO QUE NÃO É JWT É RECUSADO ---
    @Test
    void textoQueNaoEhJwtEhRecusado() {
        Assertions.assertThrows(BusinessException.class, () -> tokenService.validarToken("isso-nao-e-um-jwt"));
    }

    // --- FASE 1.6: O SERVIÇO RECUSA SUBIR COM SEGREDO CURTO OU AUSENTE ---
    @Test
    void segredoComMenosDeTrintaEDoisCaracteresImpedeASubida() {
        ReflectionTestUtils.setField(tokenService, "segredo", "curto");

        Assertions.assertThrows(IllegalStateException.class, () -> ReflectionTestUtils.invokeMethod(tokenService, "validarSegredo"));
    }

    // --- SEGREDO AUSENTE IMPEDE A SUBIDA ---
    @Test
    void segredoAusenteImpedeASubida() {
        ReflectionTestUtils.setField(tokenService, "segredo", null);

        Assertions.assertThrows(IllegalStateException.class, () -> ReflectionTestUtils.invokeMethod(tokenService, "validarSegredo"));
    }

    // --- SEGREDO COM TRINTA E DOIS CARACTERES É ACEITO ---
    @Test
    void segredoComTrintaEDoisCaracteresEhAceito() {
        ReflectionTestUtils.setField(tokenService, "segredo", "x".repeat(32));

        ReflectionTestUtils.invokeMethod(tokenService, "validarSegredo");
    }

    // --- TODO REFRESH TOKEN TEM UM jti PRÓPRIO, QUE PERMITE REGISTRAR, ROTACIONAR E REVOGAR ---
    @Test
    void usuarioSemUidNaoRecebeToken() {
        usuario.setUid(null);

        Assertions.assertThrows(IllegalStateException.class, () -> tokenService.gerarToken(usuario));
        Assertions.assertThrows(IllegalStateException.class, () -> tokenService.emitirRefreshToken(usuario));
    }

    // --- CADA REFRESH TOKEN TEM UM jti DIFERENTE ---
    @Test
    void cadaRefreshTokenTemUmJtiDiferente() {
        TokenService.RefreshEmitido primeiro = tokenService.emitirRefreshToken(usuario);
        TokenService.RefreshEmitido segundo = tokenService.emitirRefreshToken(usuario);

        Assertions.assertNotNull(primeiro.jti());
        Assertions.assertNotEquals(primeiro.jti(), segundo.jti());
        Assertions.assertEquals(primeiro.jti(), JWT.decode(primeiro.token()).getId());
    }

    // --- VALIDAR O REFRESH TOKEN DEVOLVE SUBJECT E jti ---
    @Test
    void validarRefreshTokenDevolveSubjectEJti() {
        TokenService.RefreshEmitido emitido = tokenService.emitirRefreshToken(usuario);

        TokenService.RefreshValido valido = tokenService.validarRefreshToken(emitido.token());

        Assertions.assertEquals("5400000000000007", valido.subject());
        Assertions.assertEquals(emitido.jti(), valido.jti());
    }

    // --- TOKEN INVÁLIDO OU EXPIRADO É 401, NÃO 422 ---
    @Test
    void tokenInvalidoLancaNaoAutenticadoQueEh401() {
        NaoAutenticadoException excecao = Assertions.assertThrows(NaoAutenticadoException.class,
                () -> tokenService.validarToken("isso-nao-e-um-jwt"));

        Assertions.assertEquals(401, excecao.getStatusCode().value());
    }

    // --- A EXPIRAÇÃO USA O INSTANTE ATUAL, SEM DEPENDER DO FUSO DA MÁQUINA ---
    @Test
    void expiracaoUsaOInstanteAtualSemDependerDoFusoDaMaquina() {
        Instant antes = Instant.now();

        TokenService.RefreshEmitido emitido = tokenService.emitirRefreshToken(usuario);

        // --- 600 MINUTOS CONFIGURADOS NO setUp; O ERRO DO OFFSET FIXO -03:00 DARIA HORAS DE DIFERENÇA FORA DO BRASIL ---
        long minutos = Duration.between(antes, emitido.expiraEm()).toMinutes();

        Assertions.assertTrue(minutos >= 599 && minutos <= 601, "esperava ~600 minutos, veio " + minutos);
    }
}
