package erp.uniaura.services.web.biblioteca.alterarExemplar.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Exemplar;
import erp.uniaura.persistence.entities.StatusExemplar;
import erp.uniaura.services.common.biblioteca.BuscarExemplarComponent;
import erp.uniaura.persistence.entities.StatusEmprestimo;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlterarExemplarServiceV1 extends BaseService {

    private final BuscarExemplarComponent buscarExemplarComponent;

    // --- ALTERA LOCALIZAÇÃO E STATUS DO EXEMPLAR ---
    @Transactional
    public void alterar(AlterarExemplarParamsV1 params) {
        Exemplar exemplar = buscarExemplarComponent.buscarPorUid(params.getUid());

        if (params.getStatus() == StatusExemplar.EMPRESTADO || params.getStatus() == StatusExemplar.RESERVADO) {
            throw new BusinessException("Status " + params.getStatus() + " só pode ser definido via empréstimo/reserva.");
        }

        // --- COM EMPRÉSTIMO EM ABERTO O STATUS DO EXEMPLAR É CONTROLADO PELO EMPRÉSTIMO (DEVOLUÇÃO), NÃO PELA EDIÇÃO MANUAL ---
        if (params.getStatus() != null && params.getStatus() != exemplar.getStatus() && temEmprestimoEmAberto(exemplar)) {
            throw new BusinessException("O exemplar tem um empréstimo em aberto. Registre a devolução antes de mudar o status.");
        }

        // --- CAMPO AUSENTE NÃO APAGA O QUE JÁ ESTAVA GRAVADO ---
        if (params.getLocalizacao() != null) {
            exemplar.setLocalizacao(params.getLocalizacao());
        }

        if (params.getStatus() != null) {
            exemplar.setStatus(params.getStatus());
        }

        exemplar.merge();
    }

    private boolean temEmprestimoEmAberto(Exemplar exemplar) {
        Long abertos = em()
                .createQuery("select count(e) from Emprestimo e where e.exemplar = :exemplar and e.status <> :devolvido", Long.class)
                .setParameter("exemplar", exemplar)
                .setParameter("devolvido", StatusEmprestimo.DEVOLVIDO)
                .getSingleResult();

        return abertos > 0;
    }
}
