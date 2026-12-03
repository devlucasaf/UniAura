package erp.uniaura.services.common.usuario;

import cloudsupport.services.BaseComponent;

import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ConsultarUsuarioComponent extends BaseComponent {

    // --- PELO uid, SEM FALHAR QUANDO NÃO EXISTE ---
    public Optional<Usuario> porUid(Long uid) {
        return findByUid(Usuario.class, uid);
    }

    // --- SE JÁ EXISTE ALGUM USUÁRIO DO PERFIL, ATIVO OU NÃO ---
    public boolean existeAlgumComPerfil(TipoUsuario perfil) {
        Long total = em()
                .createQuery("select count(u) from Usuario u where u.role = :perfil", Long.class)
                .setParameter("perfil", perfil)
                .getSingleResult();

        return total > 0;
    }

    // --- PELO E-MAIL, QUE É ÚNICO; SEM DIFERENCIAR MAIÚSCULAS ---
    public Optional<Usuario> porEmail(String email) {
        List<Usuario> encontrados = em()
                .createQuery("select u from Usuario u where lower(u.email) = :email", Usuario.class)
                .setParameter("email", email.toLowerCase())
                .getResultList();

        if (encontrados.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(encontrados.get(0));
    }

    // --- PELO CPF, COMPARANDO SÓ OS DÍGITOS: "529.982.247-25" E "52998224725" SÃO A MESMA PESSOA ---
    public Optional<Usuario> porCpf(String cpf) {
        String digitos = cpf.replaceAll("\\D", "");

        List<Usuario> encontrados = em()
                .createQuery("select u from Usuario u where u.cpf is not null and replace(replace(u.cpf, '.', ''), '-', '') = :cpf", Usuario.class)
                .setParameter("cpf", digitos)
                .setMaxResults(1)
                .getResultList();

        if (encontrados.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(encontrados.get(0));
    }
}
