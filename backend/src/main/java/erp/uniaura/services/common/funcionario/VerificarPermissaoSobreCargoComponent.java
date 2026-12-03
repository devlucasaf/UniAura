package erp.uniaura.services.common.funcionario;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.CargoFuncionario;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;

import org.springframework.stereotype.Component;

@Component
public class VerificarPermissaoSobreCargoComponent extends BaseComponent {

    // --- SÓ O ADMIN CRIA, PROMOVE, ALTERA OU REMOVE QUEM TEM UM CARGO COM PODER ADMINISTRATIVO ---
    public void validar(Usuario autenticado, CargoFuncionario cargoAtual, CargoFuncionario cargoNovo) {
        if (autenticado.getRole() == TipoUsuario.ADMIN) {
            return;
        }

        if (privilegiado(cargoAtual) || privilegiado(cargoNovo)) {
            throw new BusinessException("Apenas o administrador pode gerenciar funcionários com este cargo.");
        }
    }

    // --- INDICA SE O CARGO TEM PODER ADMINISTRATIVO (ADMIN OU COORDENADOR) ---
    private boolean privilegiado(CargoFuncionario cargo) {
        return cargo == CargoFuncionario.ADMIN || cargo == CargoFuncionario.COORDENADOR;
    }
}
