package erp.uniaura.services.web.material.alterarMaterial.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.persistence.entities.Material;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.material.AplicarArquivoOuLinkDoMaterialComponent;
import erp.uniaura.services.common.material.BuscarMaterialComponent;
import erp.uniaura.services.common.material.VerificarAutorizacaoDoMaterialComponent;
import erp.uniaura.services.common.turma.BuscarTurmaDisciplinaComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;
import erp.uniaura.services.common.professor.VerificarProfessorDaDisciplinaComponent;
import erp.uniaura.persistence.entities.TurmaDisciplina;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AlterarMaterialServiceV1 extends BaseService {

    private final VerificarProfessorDaDisciplinaComponent verificarProfessorDaDisciplinaComponent;
    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final BuscarMaterialComponent buscarMaterialComponent;
    private final BuscarTurmaDisciplinaComponent buscarTurmaDisciplinaComponent;
    private final VerificarAutorizacaoDoMaterialComponent verificarAutorizacaoDoMaterialComponent;
    private final AplicarArquivoOuLinkDoMaterialComponent aplicarArquivoOuLinkDoMaterialComponent;

    // --- ALTERA O MATERIAL APÓS VALIDAR A AUTORIZAÇÃO DO USUÁRIO ---
    @Transactional
    public void alterar(Long usuarioUid, AlterarMaterialParamsV1 params, MultipartFile arquivo) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);
        Material material = buscarMaterialComponent.buscarPorUid(params.getUid());

        verificarAutorizacaoDoMaterialComponent.validarPodeEditar(material, autenticado);

        if (!material.getTurmaDisciplina().getUid().equals(params.getTurmaDisciplinaUid())) {
            TurmaDisciplina destino = buscarTurmaDisciplinaComponent.buscarPorUid(params.getTurmaDisciplinaUid());

            // --- MOVER O MATERIAL PARA OUTRA TURMA EXIGE SER O RESPONSÁVEL PELA DISCIPLINA DE DESTINO TAMBÉM ---
            verificarProfessorDaDisciplinaComponent.validar(destino, autenticado);

            material.setTurmaDisciplina(destino);
        }

        material.setTitulo(params.getTitulo());
        material.setDescricao(params.getDescricao());
        material.setTipo(params.getTipo());
        material.setLinkUrl(params.getLinkUrl());

        aplicarArquivoOuLinkDoMaterialComponent.aplicar(material, params.getTipo(), params.getLinkUrl(), arquivo);

        material.merge();
    }
}
