package erp.uniaura.services.web.financeiro.removerMensalidade.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Mensalidade;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.services.common.financeiro.BuscarMensalidadeComponent;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.auditoria.RegistrarAuditoriaComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemoverMensalidadeServiceV1 extends BaseService {

    private final RegistrarAuditoriaComponent registrarAuditoriaComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final BuscarMensalidadeComponent buscarMensalidadeComponent;

    // --- MENSALIDADE JÁ PAGA TEM PAGAMENTO REGISTRADO E NÃO PODE SER APAGADA ---
    @Transactional
    public void remover(Long usuarioUid, RemoverMensalidadeParamsV1 params) {
        Mensalidade mensalidade = buscarMensalidadeComponent.buscarPorUid(params.getUid());

        // --- SÓ SE APAGA O QUE NUNCA FOI COBRADO: PENDENTE E SEM PAGAMENTO. ATRASADA É DÍVIDA, PAGA É RECEITA E CANCELADA É HISTÓRICO ---
        if (mensalidade.getStatus() != StatusMensalidade.PENDENTE) {
            throw new BusinessException("Só é possível remover uma mensalidade pendente. Para as demais, use o cancelamento.");
        }

        Long pagamentos = em()
                .createQuery("select count(p) from Pagamento p where p.mensalidade = :mensalidade", Long.class)
                .setParameter("mensalidade", mensalidade)
                .getSingleResult();

        if (pagamentos > 0) {
            throw new BusinessException("A mensalidade tem pagamento registrado e não pode ser removida.");
        }

        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);
        Long id = mensalidade.getId();
        String competencia = mensalidade.getCompetencia();

        mensalidade.remove();

        registrarAuditoriaComponent.registrar(autenticado, "MENSALIDADE_REMOVIDA", "Mensalidade", id, "Mensalidade removida: competência " + competencia);
    }
}
