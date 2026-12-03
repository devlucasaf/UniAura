package erp.uniaura.services.web.funcionario.cadastrarFuncionario.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.Uid;

import erp.uniaura.services.common.usuario.CriarUsuarioComponent;
import erp.uniaura.persistence.entities.Funcionario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.funcionario.VerificarPermissaoSobreCargoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CadastrarFuncionarioServiceV1 extends BaseService {
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final VerificarPermissaoSobreCargoComponent verificarPermissaoSobreCargoComponent;
    private final CriarUsuarioComponent criarUsuarioComponent;

    // --- CRIA O USUÁRIO E O FUNCIONÁRIO VINCULADO ---
    @Transactional
    public Uid cadastrar(Long usuarioUid, CadastrarFuncionarioParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        verificarPermissaoSobreCargoComponent.validar(autenticado, null, params.getCargo());

        Usuario usuario = criarUsuarioComponent.criar(params.getNome(), params.getEmail(), params.getSenha(), params.getCpf(), params.getTelefone(), params.getDataNascimento(), true, params.getCargo().toRoleUsuario());

        Funcionario funcionario = new Funcionario();

        funcionario.setUsuario(usuario);
        funcionario.setCargo(params.getCargo());
        funcionario.setDataAdmissao(params.getDataAdmissao());
        funcionario.setDepartamento(params.getDepartamento());
        funcionario.persist();

        return new Uid(funcionario.getUid());
    }
}
