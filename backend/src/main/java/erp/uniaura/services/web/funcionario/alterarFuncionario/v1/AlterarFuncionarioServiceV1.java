package erp.uniaura.services.web.funcionario.alterarFuncionario.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Funcionario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.funcionario.BuscarFuncionarioComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.funcionario.VerificarPermissaoSobreCargoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlterarFuncionarioServiceV1 extends BaseService {

    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final VerificarPermissaoSobreCargoComponent verificarPermissaoSobreCargoComponent;
    private final BuscarFuncionarioComponent buscarFuncionarioComponent;

    // --- ALTERA OS DADOS DO FUNCIONÁRIO E DO USUÁRIO ---
    @Transactional
    public void alterar(Long usuarioUid, AlterarFuncionarioParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);
        Funcionario funcionario = buscarFuncionarioComponent.buscarPorUid(params.getUid());

        verificarPermissaoSobreCargoComponent.validar(autenticado, funcionario.getCargo(), params.getCargo());

        Usuario usuario = funcionario.getUsuario();

        usuario.setNome(params.getNome());
        usuario.setEmail(params.getEmail());
        usuario.setCpf(params.getCpf());
        usuario.setTelefone(params.getTelefone());
        usuario.setDataNascimento(params.getDataNascimento());

        if (!funcionario.getCargo().equals(params.getCargo())) {
            usuario.setRole(params.getCargo().toRoleUsuario());
            funcionario.setCargo(params.getCargo());
        }

        usuario.merge();

        funcionario.setDataAdmissao(params.getDataAdmissao());
        funcionario.setDepartamento(params.getDepartamento());
        funcionario.merge();
    }
}
