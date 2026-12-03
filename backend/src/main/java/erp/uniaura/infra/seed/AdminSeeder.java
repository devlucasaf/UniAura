package erp.uniaura.infra.seed;

import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.services.common.usuario.ConsultarUsuarioComponent;
import erp.uniaura.services.common.usuario.CriarUsuarioComponent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private static final int TAMANHO_MINIMO_DA_SENHA = 12;

    private final ConsultarUsuarioComponent consultarUsuarioComponent;
    private final CriarUsuarioComponent criarUsuarioComponent;

    @Value("${uniaura.admin.email:}")
    private String email;

    @Value("${uniaura.admin.senha:}")
    private String senha;

    // --- CRIA O ADMINISTRADOR INICIAL SÓ QUANDO O SISTEMA AINDA NÃO TEM NENHUM ---
    @Override
    public void run(String... args) {
        if (consultarUsuarioComponent.existeAlgumComPerfil(TipoUsuario.ADMIN)) {
            return;
        }

        if (email.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "O sistema não tem nenhum administrador. Defina as variáveis de ambiente "
                    + "UNIAURA_ADMIN_EMAIL e UNIAURA_ADMIN_SENHA (mínimo de " + TAMANHO_MINIMO_DA_SENHA +
                            " caracteres) para criar o primeiro."
            );
        }

        if (senha.length() < TAMANHO_MINIMO_DA_SENHA) {
            throw new IllegalStateException("UNIAURA_ADMIN_SENHA deve ter pelo menos " + TAMANHO_MINIMO_DA_SENHA + " caracteres.");
        }

        criarUsuarioComponent.criar("Administrador", email.trim().toLowerCase(), senha,
                null, null, null, true, TipoUsuario.ADMIN);

        log.info("Administrador inicial criado com o e-mail {}.", email.trim().toLowerCase());
    }
}
