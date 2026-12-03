package erp.uniaura.infra.security;

import erp.uniaura.services.common.seguranca.RegistrarRequisicaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LoginRateLimiter {

    private static final int MAX_TENTATIVAS = 5;
    private static final Duration JANELA = Duration.ofMinutes(15);
    private static final int TAMANHO_MAXIMO_DO_EMAIL_NA_CHAVE = 120;

    private final RegistrarRequisicaoComponent registrarRequisicaoComponent;

    // --- CONTA A TENTATIVA E LANÇA 429 SE O E-MAIL JÁ USOU TODAS AS DA JANELA ---
    public void registrarTentativa(String email) {
        registrarRequisicaoComponent.registrarTransacaoPropriaRequisicao(chave(email), MAX_TENTATIVAS, JANELA);
    }

    // --- LOGIN CERTO: AS TENTATIVAS ANTERIORES DAQUELE E-MAIL DEIXAM DE CONTAR ---
    public void registrarSucesso(String email) {
        registrarRequisicaoComponent.apagarTransacaoPropriaRegistros(chave(email));
    }

    // --- NORMALIZA O E-MAIL PARA NÃO HAVER BYPASS POR DIFERENÇA DE CAIXA OU DE ESPAÇOS ---
    private String chave(String email) {
        String normalizado = "";

        if (email != null) {
            normalizado = email.trim().toLowerCase(Locale.ROOT);
        }

        if (normalizado.length() > TAMANHO_MAXIMO_DO_EMAIL_NA_CHAVE) {
            normalizado = normalizado.substring(0, TAMANHO_MAXIMO_DO_EMAIL_NA_CHAVE);
        }

        return "login|" + normalizado;
    }
}
