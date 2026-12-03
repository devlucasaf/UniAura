package erp.uniaura.services.common.arquivo;

import cloudsupport.services.BaseComponent;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.DocumentoAluno;
import erp.uniaura.persistence.entities.EntregaAtividade;
import erp.uniaura.persistence.entities.EntregaTcc;
import erp.uniaura.persistence.entities.Livro;
import erp.uniaura.persistence.entities.Material;
import erp.uniaura.persistence.entities.RelatorioEstagio;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.atividade.VerificarAutorizacaoDaAtividadeComponent;
import erp.uniaura.services.common.estagio.VerificarAcessoAoEstagioComponent;
import erp.uniaura.services.common.tcc.VerificarAcessoAoTccComponent;
import erp.uniaura.services.common.turma.VerificarAcessoATurmaComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VerificarAcessoAoArquivoComponent extends BaseComponent {

    private static final String MENSAGEM_NEGADA = "Arquivo não encontrado.";

    private static final List<TipoUsuario> EQUIPE_DOS_DOCUMENTOS = List.of(
            TipoUsuario.ADMIN,
            TipoUsuario.COORDENADOR,
            TipoUsuario.SECRETARIA
    );

    private final VerificarAutorizacaoDaAtividadeComponent verificarAutorizacaoDaAtividadeComponent;
    private final VerificarAcessoAoTccComponent verificarAcessoAoTccComponent;
    private final VerificarAcessoAoEstagioComponent verificarAcessoAoEstagioComponent;
    private final VerificarAcessoATurmaComponent verificarAcessoATurmaComponent;

    // --- VALIDA SE O USUÁRIO PODE ACESSAR O ARQUIVO INDICADO PELO CAMINHO ---
    public void validar(Usuario autenticado, String caminho) {
        if (caminho == null || caminho.isBlank()) {
            throw new BusinessException(MENSAGEM_NEGADA);
        }

        DocumentoAluno documento = primeiro(DocumentoAluno.class, "arquivoUrl", caminho);

        if (documento != null) {
            validarDocumento(autenticado, documento);

            return;
        }

        EntregaAtividade entregaDeAtividade = primeiro(EntregaAtividade.class, "arquivoUrl", caminho);

        if (entregaDeAtividade != null) {
            validarEntregaDeAtividade(autenticado, entregaDeAtividade);

            return;
        }

        EntregaTcc entregaDeTcc = primeiro(EntregaTcc.class, "arquivoUrl", caminho);

        if (entregaDeTcc != null) {
            executar(() -> verificarAcessoAoTccComponent.validarDetalhe(entregaDeTcc.getTcc(), autenticado));

            return;
        }

        Material material = primeiro(Material.class, "arquivoUrl", caminho);

        if (material != null) {
            executar(() -> verificarAcessoATurmaComponent.validarDisciplinaDaTurma(autenticado, material.getTurmaDisciplina()));

            return;
        }

        RelatorioEstagio relatorio = primeiro(RelatorioEstagio.class, "comprovanteUrl", caminho);

        if (relatorio != null) {
            executar(() -> verificarAcessoAoEstagioComponent.validar(relatorio.getEstagio(), autenticado));

            return;
        }

        if (primeiro(Livro.class, "capaUrl", caminho) != null) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- DOCUMENTO PESSOAL: O PRÓPRIO ALUNO E A EQUIPE ADMINISTRATIVA ---
    private void validarDocumento(Usuario autenticado, DocumentoAluno documento) {
        if (EQUIPE_DOS_DOCUMENTOS.contains(autenticado.getRole())) {
            return;
        }

        if (autenticado.getRole() == TipoUsuario.ALUNO && documento.getAluno().getUsuario().getUid().equals(autenticado.getUid())) {
            return;
        }

        throw new BusinessException(MENSAGEM_NEGADA);
    }

    // --- PERMITE AO ALUNO DONO OU A QUEM PODE EDITAR A ATIVIDADE ---
    private void validarEntregaDeAtividade(Usuario autenticado, EntregaAtividade entrega) {
        if (autenticado.getRole() == TipoUsuario.ALUNO && entrega.getAluno().getUsuario().getUid().equals(autenticado.getUid())) {
            return;
        }

        executar(() -> verificarAutorizacaoDaAtividadeComponent.validarPodeEditar(entrega.getAtividade(), autenticado));
    }

    // --- AS VERIFICAÇÕES DE VÍNCULO LANÇAM MENSAGENS PRÓPRIAS ---
    private void executar(Runnable verificacao) {
        try {
            verificacao.run();
        } catch (BusinessException ex) {
            throw new BusinessException(MENSAGEM_NEGADA);
        }
    }

    // --- BUSCA O PRIMEIRO REGISTRO DO TIPO CUJO CAMPO CASA COM O CAMINHO ---
    private <T> T primeiro(Class<T> tipo, String campo, String caminho) {
        return em()
                .createQuery("select e from " + tipo.getSimpleName() + " e where e." + campo + " = :caminho", tipo)
                .setParameter("caminho", caminho)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
