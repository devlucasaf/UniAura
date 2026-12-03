package erp.uniaura.services.web.atividadeComplementar.registrarAtividadeComplementar.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.Uid;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.AtividadeComplementar;
import erp.uniaura.persistence.entities.StatusAtividadeComplementar;
import erp.uniaura.services.common.aluno.BuscarAlunoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrarAtividadeComplementarServiceV1 extends BaseService {

    private final BuscarAlunoComponent buscarAlunoComponent;

    // --- O ALUNO REGISTRA A ATIVIDADE; ELA NASCE PENDENTE ATÉ A COORDENAÇÃO ANALISAR ---
    @Transactional
    public Uid registrar(Long usuarioUid, RegistrarAtividadeComplementarParamsV1 params) {
        Aluno aluno = buscarAlunoComponent.buscarPorUsuarioUid(usuarioUid);

        AtividadeComplementar atividade = new AtividadeComplementar();

        atividade.setAluno(aluno);
        atividade.setDescricao(params.getDescricao().trim());
        atividade.setCategoria(params.getCategoria());
        atividade.setHoras(params.getHoras());
        atividade.setStatus(StatusAtividadeComplementar.PENDENTE);
        atividade.persist();

        return new Uid(atividade.getUid());
    }
}
