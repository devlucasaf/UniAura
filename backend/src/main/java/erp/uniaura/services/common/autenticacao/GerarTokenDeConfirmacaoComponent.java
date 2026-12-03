package erp.uniaura.services.common.autenticacao;

import cloudsupport.services.BaseComponent;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class GerarTokenDeConfirmacaoComponent extends BaseComponent {

    // --- UM TOKEN NOVO E O HASH DELE ---
    public record TokenGerado(String token, String hash) {
    }

    private final SecureRandom random = new SecureRandom();

    // --- 32 BYTES ALEATÓRIOS EM BASE64 URL, 43 CARACTERES ---
    public TokenGerado gerarTokenConfirmacao() {
        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        return new TokenGerado(token, hashDe(token));
    }

    // --- O HASH QUE SE PROCURA NO BANCO QUANDO O LINK VOLTA ---
    public String hashDe(String token) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException excecao) {
            throw new IllegalStateException("SHA-256 não está disponível nesta JVM.", excecao);
        }
    }
}
