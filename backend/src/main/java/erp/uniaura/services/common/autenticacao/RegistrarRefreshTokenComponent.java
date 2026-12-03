package erp.uniaura.services.common.autenticacao;

import cloudsupport.services.BaseComponent;

import erp.uniaura.infra.security.TokenService.RefreshEmitido;
import erp.uniaura.persistence.entities.RefreshToken;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;

@Component
public class RegistrarRefreshTokenComponent extends BaseComponent {

    // --- GRAVA O REFRESH TOKEN RECÉM-EMITIDO ---
    @Transactional
    public void registrarRefreshTokenRecemEmitido(Usuario usuario, RefreshEmitido emitido) {
        RefreshToken registro = new RefreshToken();

        registro.setUsuario(usuario);
        registro.setJtiHash(hashDoJti(emitido.jti()));
        registro.setEmitidoEm(OffsetDateTime.now());
        registro.setExpiraEm(emitido.expiraEm().atOffset(ZoneOffset.UTC));
        registro.persist();
    }

    // --- SHA-256 EM HEXADECIMAL ---
    public String hashDoJti(String jti) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(jti.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException excecao) {
            throw new IllegalStateException("SHA-256 não está disponível nesta JVM.", excecao);
        }
    }
}
