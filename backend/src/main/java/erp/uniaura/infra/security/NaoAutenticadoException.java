package erp.uniaura.infra.security;

import cloudsupport.services.BusinessException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public class NaoAutenticadoException extends BusinessException {

    public NaoAutenticadoException() {
        super("Sessão inválida ou expirada. Entre novamente.");
    }

    // --- 401: O CLIENTE SABE QUE PRECISA AUTENTICAR DE NOVO ---
    @Override
    public HttpStatusCode getStatusCode() {
        return HttpStatus.UNAUTHORIZED;
    }
}
