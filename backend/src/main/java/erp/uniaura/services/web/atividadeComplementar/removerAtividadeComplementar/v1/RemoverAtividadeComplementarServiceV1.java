package erp.uniaura.services.web.atividadeComplementar.removerAtividadeComplementar.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.AtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;
import erp.uniaura.services.common.atividadeComplementar.BuscarAtividadeComplementarComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RemoverAtividadeComplementarServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;
    private final BuscarAtividadeComplementarComponent buscarAtividadeComplementarComponent;

    // --- O ALUNO SÓ REMOVE ATIVIDADE PRÓPRIA E AINDA NÃO ANALISADA ---
    @Transactional
    public void remover(Long usuarioUid, RemoverAtividadeComplementarParamsV1 params) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);
        AtividadeComplementar atividade = buscarAtividadeComplementarComponent.buscarPorUid(params.getUid());

        if (!atividade.getAluno().getId().equals(aluno.getId())) {
            throw new BusinessException("Atividade complementar não encontrada.");
        }

        if (atividade.getStatus() != StatusAtividadeComplementar.PENDENTE) {
            throw new BusinessException("Só é possível removerAluno atividades que ainda não foram analisadas.");
        }

        atividade.remove();
    }
}
