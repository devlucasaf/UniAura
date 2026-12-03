package erp.uniaura.services.web.arquivo.baixarArquivo.v1;

import cloudsupport.security.IsAuthenticated;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;

@Ws
@RequiredArgsConstructor
public class BaixarArquivoWsV1 extends BaseWs {

    private final BaixarArquivoServiceV1 baixarArquivoServiceV1;

    // --- ENDPOINT QUE BAIXA UM ARQUIVO ENVIADO (DOCUMENTO, ENTREGA, MATERIAL, COMPROVANTE OU CAPA) ---
    @GetMapping
    @IsAuthenticated
    @Operation(summary = "Baixa um arquivo enviado",
            description = "Devolve o arquivo como anexo, se o usuário tem acesso ao registro a que ele pertence (o mesmo vínculo exigido para consultar o registro). "
                    + "Os arquivos não são mais servidos por caminho público. Erro 422 se o arquivo não existir ou se o usuário não tiver acesso.")
    public ResponseEntity<Resource> baixar(@LoggedInUserId String usuarioUid, @Valid @ParameterObject BaixarArquivoParamsV1 params) {
        ArquivoParaDownloadV1 arquivo = baixarArquivoServiceV1.baixar(Long.valueOf(usuarioUid), params);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(arquivo.tipoDeConteudo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(arquivo.nome(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(arquivo.conteudo());
    }
}
