package erp.uniaura.services.web.arquivo.baixarArquivo.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.infra.storage.PoliticaDeArquivos;
import erp.uniaura.infra.storage.StorageService;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.arquivo.VerificarAcessoAoArquivoComponent;
import erp.uniaura.services.common.usuario.BuscarUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BaixarArquivoServiceV1 extends BaseService {

    // --- O NOME GRAVADO É "<uuid de 36 caracteres>-<nome>.<extensão>"; O USUÁRIO RECEBE SÓ "<nome>.<extensão>" ---
    private static final int TAMANHO_DO_PREFIXO_UUID = 37;

    private final BuscarUsuarioComponent buscarUsuarioComponent;
    private final VerificarAcessoAoArquivoComponent verificarAcessoAoArquivoComponent;
    private final StorageService storageService;

    // --- ENTREGA O ARQUIVO SE O USUÁRIO TEM ACESSO AO REGISTRO A QUE ELE PERTENCE ---
    @Transactional(readOnly = true)
    public ArquivoParaDownloadV1 baixar(Long usuarioUid, BaixarArquivoParamsV1 params) {
        Usuario autenticado = buscarUsuarioComponent.buscarAutenticadoPorUid(usuarioUid);

        verificarAcessoAoArquivoComponent.validar(autenticado, params.getCaminho());

        Resource conteudo = storageService.carregar(params.getCaminho());
        String nomeGravado = conteudo.getFilename();
        String nome = nomeGravado;

        if (nomeGravado != null && nomeGravado.length() > TAMANHO_DO_PREFIXO_UUID) {
            nome = nomeGravado.substring(TAMANHO_DO_PREFIXO_UUID);
        }

        String extensao = PoliticaDeArquivos.extensaoDe(nomeGravado);

        return new ArquivoParaDownloadV1(conteudo, nome, PoliticaDeArquivos.tipoDeConteudo(extensao));
    }
}
