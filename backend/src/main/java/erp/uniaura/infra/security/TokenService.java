package erp.uniaura.infra.security;

import erp.uniaura.persistence.entities.Usuario;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class TokenService {

    private static final int    SEGREDO_MINIMO = 32;
    private static final String CLAIM_PERFIL = "roles";
    private static final String CLAIM_ID_USUARIO = "user_id";
    private static final String CLAIM_TIPO = "type";
    private static final String PREFIXO_AUTORIDADE = "ROLE_";
    private static final String TIPO_ACESSO = "access";
    private static final String TIPO_RENOVACAO = "refresh";

    // --- UM REFRESH TOKEN RECÉM-EMITIDO: O TEXTO PARA O CLIENTE E O jti PARA A TABELA RefreshToken ---
    public record RefreshEmitido(String token, String jti, Instant expiraEm) {
    }

    // --- O QUE UM REFRESH TOKEN VÁLIDO DIZ SOBRE SI ---
    public record RefreshValido(String subject, String jti) {
    }

    @Value("${security.jwt.secret}")
    private String segredo;

    @Value("${security.jwt.issuer}")
    private String emissor;

    @Value("${security.jwt.expiration-minutes}")
    private long minutosExpiracao;

    @Value("${security.jwt.refresh-expiration-minutes}")
    private long minutosExpiracaoRenovacao;

    // --- RECUSA SUBIR COM UM SEGREDO CURTO ---
    @PostConstruct
    void validarSegredo() {
        if (segredo == null || segredo.length() < SEGREDO_MINIMO) {
            throw new IllegalStateException("security.jwt.secret deve ter pelo menos " + SEGREDO_MINIMO
                    + " caracteres. Defina JWT_SECRET (ou o valor no application-local.properties).");
        }
    }

    // --- GERA O ACCESS TOKEN ---
    public String gerarToken(Usuario usuario) {
        return JWT.create()
                .withIssuer(emissor)
                .withSubject(uidDe(usuario))
                .withClaim(CLAIM_ID_USUARIO, uidDe(usuario))
                .withArrayClaim(CLAIM_PERFIL, new String[]{PREFIXO_AUTORIDADE + usuario.getRole().name()})
                .withClaim(CLAIM_TIPO, TIPO_ACESSO)
                .withIssuedAt(Instant.now())
                .withExpiresAt(expiracao(minutosExpiracao))
                .sign(algoritmo());
    }

    // --- EMITE O REFRESH TOKEN COM UM jti ÚNICO ---
    public RefreshEmitido emitirRefreshToken(Usuario usuario) {
        String jti = UUID.randomUUID().toString();
        Instant expiraEm = expiracao(minutosExpiracaoRenovacao);

        String token = JWT.create()
                .withIssuer(emissor)
                .withSubject(uidDe(usuario))
                .withJWTId(jti)
                .withClaim(CLAIM_ID_USUARIO, uidDe(usuario))
                .withClaim(CLAIM_TIPO, TIPO_RENOVACAO)
                .withIssuedAt(Instant.now())
                .withExpiresAt(expiraEm)
                .sign(algoritmo());

        return new RefreshEmitido(token, jti, expiraEm);
    }

    // --- VALIDA UM ACCESS TOKEN E RETORNA O SUBJECT ---
    public String validarToken(String token) {
        DecodedJWT decodificado = verificar(token);
        String tipo = decodificado.getClaim(CLAIM_TIPO).asString();
        if (tipo != null && !TIPO_ACESSO.equals(tipo)) {
            throw new NaoAutenticadoException();
        }
        return decodificado.getSubject();
    }

    // --- VALIDA UM REFRESH TOKEN; INVÁLIDO, EXPIRADO, DE OUTRO TIPO OU SEM jti É 401 ---
    public RefreshValido validarRefreshToken(String token) {
        DecodedJWT decodificado = verificar(token);
        String tipo = decodificado.getClaim(CLAIM_TIPO).asString();

        if (!TIPO_RENOVACAO.equals(tipo) || decodificado.getId() == null) {
            throw new NaoAutenticadoException();
        }

        return new RefreshValido(decodificado.getSubject(), decodificado.getId());
    }

    // --- VERIFICA ASSINATURA, EMISSOR E VALIDADE DO TOKEN ---
    private DecodedJWT verificar(String token) {
        try {
            JWTVerifier verificador = JWT.require(algoritmo())
                    .withIssuer(emissor)
                    .build();
            return verificador.verify(token);
        } catch (JWTVerificationException ex) {
            throw new NaoAutenticadoException();
        }
    }

    // --- O uid É GERADO NA GRAVAÇÃO ---
    private String uidDe(Usuario usuario) {
        if (usuario.getUid() == null) {
            throw new IllegalStateException("O usuário " + usuario.getEmail() + " não tem uid; não é possível emitir token.");
        }

        return usuario.getUid().toString();
    }

    // --- HMAC256 USANDO O SECRET CONFIGURADO ---
    private Algorithm algoritmo() {
        return Algorithm.HMAC256(segredo);
    }

    // --- Instant DE EXPIRAÇÃO A PARTIR DE AGORA, EM UTC; O Instant NÃO TEM FUSO, ENTÃO NÃO HÁ OFFSET FIXO PARA ERRAR ---
    private Instant expiracao(long minutos) {
        return Instant.now().plus(Duration.ofMinutes(minutos));
    }
}
