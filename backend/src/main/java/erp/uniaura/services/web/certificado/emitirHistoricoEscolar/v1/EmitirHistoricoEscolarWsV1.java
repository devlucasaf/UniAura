package erp.uniaura.services.web.certificado.emitirHistoricoEscolar.v1;

import cloudsupport.security.HasAnyAuthority;
import cloudsupport.security.LoggedInUserId;
import cloudsupport.services.web.BaseWs;
import cloudsupport.services.web.Ws;

import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Ws
@RequiredArgsConstructor
public class EmitirHistoricoEscolarWsV1 extends BaseWs {

    private final EmitirHistoricoEscolarServiceV1 emitirHistoricoEscolarServiceV1;

    // --- ENDPOINT QUE EMITE O HISTÓRICO ESCOLAR EM PDF ---
    @PostMapping
    @HasAnyAuthority({"'ROLE_ALUNO'", "'ROLE_SECRETARIA'", "'ROLE_COORDENADOR'", "'ROLE_ADMIN'"})
    @Operation(summary = "Emite o histórico escolar do aluno em PDF",
            description = "Gera o PDF com todas as notas lançadas, registra a emissão com um código de verificação e devolve o arquivo como anexo. É POST porque grava a emissão; um GET poderia ser repetido por prefetch ou rastreador e emitir documentos. "
                    + "O aluno só emite o próprio documento; a equipe emite de qualquer aluno. Erro 422 se o aluno não existir ou se o aluno tentar emitir o documento de outra pessoa.")
    public ResponseEntity<byte[]> emitir(@LoggedInUserId String usuarioUid, @Valid @RequestBody EmitirHistoricoEscolarParamsV1 params) {
        byte[] pdf = emitirHistoricoEscolarServiceV1.emitir(Long.valueOf(usuarioUid), params);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"historico-escolar.pdf\"")
                .body(pdf);
    }
}
