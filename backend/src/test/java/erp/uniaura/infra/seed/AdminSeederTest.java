package erp.uniaura.infra.seed;

import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.services.common.usuario.ConsultarUsuarioComponent;
import erp.uniaura.services.common.usuario.CriarUsuarioComponent;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import org.springframework.test.util.ReflectionTestUtils;

class AdminSeederTest {

    private ConsultarUsuarioComponent consultar;
    private CriarUsuarioComponent criar;
    private AdminSeeder seeder;

    // --- CRIA OS MOCKS E O SEEDER ANTES DE CADA TESTE ---
    @BeforeEach
    void preparar() {
        consultar = Mockito.mock(ConsultarUsuarioComponent.class);
        criar = Mockito.mock(CriarUsuarioComponent.class);
        seeder = new AdminSeeder(consultar, criar);
    }

    // --- DEFINE O E-MAIL E A SENHA DO SEEDER VIA REFLEXÃO ---
    private void configurar(String email, String senha) {
        ReflectionTestUtils.setField(seeder, "email", email);
        ReflectionTestUtils.setField(seeder, "senha", senha);
    }

    // --- COM ADMINISTRADOR EXISTENTE NÃO PRECISA DE VARIÁVEIS E NÃO CRIA NADA ---
    @Test
    void comAdministradorExistenteNaoPrecisaDeVariaveisENaoCriaNada() {
        Mockito.when(consultar.existeAlgumComPerfil(TipoUsuario.ADMIN)).thenReturn(true);
        configurar("", "");

        seeder.run();

        Mockito.verify(criar, Mockito.never()).criar(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
    }

    // --- SEM ADMINISTRADOR E SEM VARIÁVEIS A APLICAÇÃO SE RECUSA A SUBIR ---
    @Test
    void semAdministradorESemVariaveisAAplicacaoSeRecusaASubir() {
        Mockito.when(consultar.existeAlgumComPerfil(TipoUsuario.ADMIN)).thenReturn(false);
        configurar("", "");

        Assertions.assertThrows(IllegalStateException.class, () -> seeder.run());
        Mockito.verify(criar, Mockito.never()).criar(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
    }

    // --- SEM ADMINISTRADOR E COM SENHA CURTA A APLICAÇÃO SE RECUSA A SUBIR ---
    @Test
    void semAdministradorEComSenhaCurtaAAplicacaoSeRecusaASubir() {
        Mockito.when(consultar.existeAlgumComPerfil(TipoUsuario.ADMIN)).thenReturn(false);
        configurar("admin@uniaura.edu.br", "curta123");

        Assertions.assertThrows(IllegalStateException.class, () -> seeder.run());
        Mockito.verify(criar, Mockito.never()).criar(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
    }

    // --- A SENHA ANTIGA DO CÓDIGO NÃO PASSA MAIS NEM COMO VALOR INFORMADO ---
    @Test
    void asenhaAntigaAdmin123NaoEhAceita() {
        Mockito.when(consultar.existeAlgumComPerfil(TipoUsuario.ADMIN)).thenReturn(false);
        configurar("admin@escola.com", "admin123");

        Assertions.assertThrows(IllegalStateException.class, () -> seeder.run());
    }

    // --- SEM ADMINISTRADOR E COM VARIÁVEIS VÁLIDAS CRIA O ADMINISTRADOR COM E-MAIL EM MINÚSCULAS ---
    @Test
    void semAdministradorEComVariaveisValidasCriaOAdministradorComEmailEmMinusculas() {
        Mockito.when(consultar.existeAlgumComPerfil(TipoUsuario.ADMIN)).thenReturn(false);
        configurar("  Admin@Uniaura.edu.br ", "uma-senha-bem-longa-123");

        seeder.run();

        Mockito.verify(criar).criar(ArgumentMatchers.eq("Administrador"),
                ArgumentMatchers.eq("admin@uniaura.edu.br"),
                ArgumentMatchers.eq("uma-senha-bem-longa-123"),
                ArgumentMatchers.eq(null),
                ArgumentMatchers.eq(null), ArgumentMatchers.eq(null),
                ArgumentMatchers.eq(true),
                ArgumentMatchers.eq(TipoUsuario.ADMIN)
        );
    }
}
