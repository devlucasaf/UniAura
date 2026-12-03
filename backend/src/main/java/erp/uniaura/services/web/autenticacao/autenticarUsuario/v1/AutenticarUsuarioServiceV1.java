package erp.uniaura.services.web.autenticacao.autenticarUsuario.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.infra.security.LoginRateLimiter;
import erp.uniaura.infra.security.TokenService;
import erp.uniaura.infra.security.TokenService.RefreshEmitido;
import erp.uniaura.infra.security.UsuarioDetails;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.RegistrarRefreshTokenComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AutenticarUsuarioServiceV1 extends BaseService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final LoginRateLimiter loginRateLimiter;
    private final RegistrarRefreshTokenComponent registrarRefreshTokenComponent;

    // --- AUTENTICA O USUÁRIO E RETORNA TOKEN E REFRESH TOKEN (ESTE, REGISTRADO NO BANCO PARA PODER SER ROTACIONADO E REVOGADO) ---
    // DE PROPÓSITO SEM @Transactional: o limite de tentativas grava em transação própria (REQUIRES_NEW), que precisa de uma SEGUNDA conexão.
    // Com uma transação aberta por fora, cada login em andamento seguraria uma conexão esperando outra e, com tantos logins simultâneos
    // quantas são as conexões do pool, todos travariam (esgotamento do pool). A gravação do refresh token tem a transação dela mesma.
    public AutenticarUsuarioRetornoV1 autenticar(AutenticarUsuarioParamsV1 params) {
        loginRateLimiter.registrarTentativa(params.getEmail());
        try {
            Authentication autenticacao = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(params.getEmail(), params.getSenha()));
            Usuario usuario = ((UsuarioDetails) autenticacao.getPrincipal()).getUsuario();
            loginRateLimiter.registrarSucesso(params.getEmail());
            return montarRetorno(usuario);
        } catch (AuthenticationException excecao) {
            // --- SENHA ERRADA, USUÁRIO INEXISTENTE, INATIVO OU BLOQUEADO: A MESMA MENSAGEM; A TENTATIVA JÁ FOI CONTADA ACIMA ---
            throw new BusinessException("E-mail ou senha inválidos.");
        }
    }

    // --- MONTA O RETORNO COM TOKEN, REFRESH TOKEN E DADOS DO USUÁRIO ---
    private AutenticarUsuarioRetornoV1 montarRetorno(Usuario usuario) {
        AutenticarUsuarioUsuarioRetornoV1 dadosDoUsuario = new AutenticarUsuarioUsuarioRetornoV1();
        dadosDoUsuario.setUid(usuario.getUid());
        dadosDoUsuario.setNome(usuario.getNome());
        dadosDoUsuario.setEmail(usuario.getEmail());
        dadosDoUsuario.setRole(usuario.getRole());

        RefreshEmitido refresh = tokenService.emitirRefreshToken(usuario);
        registrarRefreshTokenComponent.registrarRefreshTokenRecemEmitido(usuario, refresh);

        AutenticarUsuarioRetornoV1 retorno = new AutenticarUsuarioRetornoV1();
        retorno.setToken(tokenService.gerarToken(usuario));
        retorno.setRefreshToken(refresh.token());
        retorno.setUsuario(dadosDoUsuario);
        return retorno;
    }
}
