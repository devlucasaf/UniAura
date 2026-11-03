package erp.uniaura.services.web.atividadeComplementar.analisarAtividadeComplementar.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.AtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.atividadeComplementar.BuscarAtividadeComplementarComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AnalisarAtividadeComplementarServiceV1 extends BaseService {

    private final BuscarAtividadeComplementarComponent buscarAtividadeComplementarComponent;

    // --- APROVA OU RECUSA UMA ATIVIDADE PENDENTE E REGISTRA QUEM DECIDIU ---
    @Transactional
    public void analisar(Long usuarioId, AnalisarAtividadeComplementarParamsV1 params) {
        AtividadeComplementar atividade = buscarAtividadeComplementarComponent.buscarPorUid(params.getUid());

        if (atividade.getStatus() != StatusAtividadeComplementar.PENDENTE) {
            throw new BusinessException("Esta atividade já foi analisada.");
        }

        if (params.getDecisao() == StatusAtividadeComplementar.PENDENTE) {
            throw new BusinessException("A decisão deve ser APROVADA ou RECUSADA.");
        }

        if (params.getDecisao() == StatusAtividadeComplementar.RECUSADA
                && (params.getMotivo() == null || params.getMotivo().isBlank())) {
            throw new BusinessException("Informe o motivo da recusa.");
        }

        atividade.setStatus(params.getDecisao());
        atividade.setAnalisadaPor(em().getReference(Usuario.class, usuarioId));
        atividade.setAnalisadaEm(LocalDateTime.now());

        if (params.getDecisao() == StatusAtividadeComplementar.RECUSADA) {
            atividade.setMotivoRecusa(params.getMotivo().trim());
        }
    }
}
