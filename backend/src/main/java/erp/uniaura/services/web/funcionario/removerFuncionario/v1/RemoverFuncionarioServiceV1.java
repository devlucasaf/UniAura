package erp.uniaura.services.web.funcionario.removerFuncionario.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Funcionario;
import erp.uniaura.services.common.funcionario.BuscarFuncionarioComponent;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.funcionario.VerificarPermissaoSobreCargoComponent;
import erp.uniaura.services.common.usuario.DesativarUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemoverFuncionarioServiceV1 extends BaseService {

    private final DesativarUsuarioComponent desativarUsuarioComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final VerificarPermissaoSobreCargoComponent verificarPermissaoSobreCargoComponent;
    private final BuscarFuncionarioComponent buscarFuncionarioComponent;

    // --- REMOVE O FUNCIONÁRIO PELO UID ---
    @Transactional
    public void remover(Long usuarioUid, RemoverFuncionarioParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);
        Funcionario funcionario = buscarFuncionarioComponent.buscarPorUid(params.getUid());

        verificarPermissaoSobreCargoComponent.validar(autenticado, funcionario.getCargo(), null);

        Usuario usuarioDoFuncionario = funcionario.getUsuario();

        funcionario.remove();

        desativarUsuarioComponent.desativar(usuarioDoFuncionario);
    }
}
