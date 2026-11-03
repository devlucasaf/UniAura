package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BusinessException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public class ExcessoDeRequisicoesException extends BusinessException {

    public ExcessoDeRequisicoesException() {
        super("Muitas tentativas em pouco tempo. Aguarde alguns minutos e tente novamente.");
    }

    // --- 429, E NÃO OS 422 DOS ERROS DE NEGÓCIO COMUNS, PARA O CLIENTE SABER QUE É LIMITE DE USO ---
    @Override
    public HttpStatusCode getStatusCode() {
        return HttpStatus.TOO_MANY_REQUESTS;
    }
}
