package erp.uniaura.services.web.arquivo.baixarArquivo.v1;

import org.springframework.core.io.Resource;

// --- O QUE O SERVIÇO ENTREGA AO ENDPOINT: O CONTEÚDO, O NOME PARA O USUÁRIO E O TIPO DE CONTEÚDO ---
public record ArquivoParaDownloadV1(Resource conteudo, String nome, String tipoDeConteudo) {
}
