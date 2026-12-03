package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BaseComponent;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class ObterIpDoClienteComponent extends BaseComponent {

    private static final String SEM_IP = "desconhecido";

    // --- IP DE QUEM FEZ A REQUISIÇÃO ---
    public String obterIPRequisicao() {
        RequestAttributes atributos = RequestContextHolder.getRequestAttributes();

        if (!(atributos instanceof ServletRequestAttributes servlet)) {
            return SEM_IP;
        }

        HttpServletRequest requisicao = servlet.getRequest();

        if (requisicao.getRemoteAddr() == null) {
            return SEM_IP;
        }

        return limitarQuantidadeCaracteresIP(requisicao.getRemoteAddr());
    }

    // --- UM IP TEM NO MÁXIMO 45 CARACTERES ---
    private String limitarQuantidadeCaracteresIP(String ip) {
        if (ip.length() > 45) {
            return ip.substring(0, 45);
        }

        return ip;
    }
}
