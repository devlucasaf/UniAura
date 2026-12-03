package erp.uniaura.services.web.financeiro.cancelarMensalidade.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Mensalidade;
import erp.uniaura.persistence.entities.StatusMensalidade;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.auditoria.RegistrarAuditoriaComponent;
import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;
import erp.uniaura.services.common.financeiro.BuscarMensalidadeComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancelarMensalidadeServiceV1 extends BaseService {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;
    private final BuscarMensalidadeComponent buscarMensalidadeComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final RegistrarAuditoriaComponent registrarAuditoriaComponent;

    // --- CANCELA A MENSALIDADE EM ABERTO; PAGA OU JÁ CANCELADA NÃO MUDA ---
    @Transactional
    public void cancelar(Long usuarioUid, CancelarMensalidadeParamsV1 params) {
        // --- A MESMA CHAVE DO PAGAMENTO: CANCELAR E PAGAR AO MESMO TEMPO NÃO PODEM PASSAR OS DOIS ---
        obterLockExclusivoComponent.obter("uniaura:mensalidade:" + params.getUid());

        Mensalidade mensalidade = buscarMensalidadeComponent.buscarPorUid(params.getUid());
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        if (mensalidade.getStatus() != StatusMensalidade.PENDENTE && mensalidade.getStatus() != StatusMensalidade.ATRASADA) {
            throw new BusinessException("Só é possível cancelar uma mensalidade pendente ou atrasada.");
        }

        mensalidade.setStatus(StatusMensalidade.CANCELADA);
        mensalidade.merge();

        registrarAuditoriaComponent.registrar(autenticado, "MENSALIDADE_CANCELADA", "Mensalidade", mensalidade.getId(),
                "Mensalidade cancelada: competência " + mensalidade.getCompetencia());
    }
}
