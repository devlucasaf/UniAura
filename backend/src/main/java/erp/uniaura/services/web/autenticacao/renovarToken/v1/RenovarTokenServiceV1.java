package erp.uniaura.services.web.autenticacao.renovarToken.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.infra.security.NaoAutenticadoException;
import erp.uniaura.infra.security.TokenService;
import erp.uniaura.infra.security.TokenService.RefreshEmitido;
import erp.uniaura.infra.security.TokenService.RefreshValido;
import erp.uniaura.persistence.entities.RefreshToken;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.RegistrarRefreshTokenComponent;
import erp.uniaura.services.common.autenticacao.RevogarRefreshTokensDoUsuarioComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RenovarTokenServiceV1 extends BaseService {

    private final TokenService tokenService;
    private final RegistrarRefreshTokenComponent registrarRefreshTokenComponent;
    private final RevogarRefreshTokensDoUsuarioComponent revogarRefreshTokensDoUsuarioComponent;

    // --- noRollbackFor: A REVOGAÇÃO FEITA ANTES DE RECUSAR (REUSO, USUÁRIO INATIVO) PRECISA SER GRAVADA MESMO COM A RESPOSTA DE ERRO ---
    // --- CADA REFRESH TOKEN SERVE UMA ÚNICA VEZ: A RENOVAÇÃO REVOGA O ATUAL E EMITE UM NOVO (ROTAÇÃO) ---
    @Transactional(noRollbackFor = BusinessException.class)
    public RenovarTokenRetornoV1 renovar(RenovarTokenParamsV1 params) {
        RefreshValido valido = tokenService.validarRefreshToken(params.getRefreshToken());

        RefreshToken registrado = buscarRegistro(valido.jti());

        // --- O jti NÃO ESTÁ NO BANCO (ASSINADO PELO SERVIDOR, MAS NUNCA REGISTRADO, EX.: EMITIDO ANTES DESTA FASE) ---
        if (registrado == null) {
            throw new NaoAutenticadoException();
        }

        Usuario usuario = registrado.getUsuario();

        // --- UM TOKEN JÁ USADO REAPARECEU: QUEM O APRESENTA NÃO É QUEM O RECEBEU (OU HÁ DOIS CLIENTES DISPUTANDO), ENTÃO ENCERRA TODAS AS SESSÕES ---
        if (registrado.getRevogadoEm() != null) {
            revogarRefreshTokensDoUsuarioComponent.revogarTodosRefreshTokensUsuario(usuario);

            throw new NaoAutenticadoException();
        }

        if (OffsetDateTime.now().isAfter(registrado.getExpiraEm())) {
            throw new NaoAutenticadoException();
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            revogarRefreshTokensDoUsuarioComponent.revogarTodosRefreshTokensUsuario(usuario);

            throw new NaoAutenticadoException();
        }

        registrado.setRevogadoEm(OffsetDateTime.now());
        registrado.merge();

        RefreshEmitido novo = tokenService.emitirRefreshToken(usuario);
        registrarRefreshTokenComponent.registrarRefreshTokenRecemEmitido(usuario, novo);

        RenovarTokenRetornoV1 retorno = new RenovarTokenRetornoV1();

        retorno.setToken(tokenService.gerarToken(usuario));
        retorno.setRefreshToken(novo.token());

        return retorno;
    }

    // --- ACHA O REGISTRO PELO HASH DO jti ---
    private RefreshToken buscarRegistro(String jti) {
        List<RefreshToken> encontrados = em()
                .createQuery("select r from RefreshToken r join fetch r.usuario where r.jtiHash = :hash", RefreshToken.class)
                .setParameter("hash", registrarRefreshTokenComponent.hashDoJti(jti))
                .getResultList();

        if (encontrados.isEmpty()) {
            return null;
        }

        return encontrados.get(0);
    }
}
