package erp.uniaura.services.web.autenticacao.redefinirSenha.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.PedidoRecuperacaoSenha;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.InvalidarPedidosDeRecuperacaoComponent;
import erp.uniaura.services.common.autenticacao.RevogarRefreshTokensDoUsuarioComponent;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.usuario.ConsultarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedefinirSenhaServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private static final int MAX_ERROS_DO_CODIGO = 5;

    // --- UMA ÚNICA MENSAGEM PARA PEDIDO INEXISTENTE, EXPIRADO, JÁ USADO, CÓDIGO ERRADO OU USUÁRIO INATIVO ---
    static final String MENSAGEM_CODIGO_INVALIDO = "Código inválido ou expirado. Solicite um novo código.";

    private final ConsultarUsuarioComponent consultarUsuarioComponent;
    private final InvalidarPedidosDeRecuperacaoComponent invalidarPedidosDeRecuperacaoComponent;
    private final RevogarRefreshTokensDoUsuarioComponent revogarRefreshTokensDoUsuarioComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;
    private final PasswordEncoder passwordEncoder;

    // --- A CONTAGEM DE ERROS PRECISA SER GRAVADA MESMO QUANDO A RESPOSTA É UM ERRO (SENÃO O LIMITE NUNCA SERIA ATINGIDO): POR ISSO A TRANSAÇÃO CONFIRMA MESMO QUANDO O NEGÓCIO RECUSA ---
    public void redefinir(RedefinirSenhaParamsV1 params) {
        String email = params.getEmail().trim().toLowerCase();
        String codigo = params.getCodigo().trim().toUpperCase();

        limitarRequisicoesComponent.limitarPorIp("redefinirSenha", 20, Duration.ofHours(1));

        executarEmTransacaoComponent.executarConfirmandoMesmoQuandoNegocioRecusaSemRetorno(() -> redefinirEmTransacao(params, email, codigo));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private void redefinirEmTransacao(RedefinirSenhaParamsV1 params, String email, String codigo) {
        Usuario usuario = consultarUsuarioComponent.porEmail(email).orElse(null);
        PedidoRecuperacaoSenha pedido = null;

        if (usuario != null) {
            pedido = buscarPedidoPendente(usuario);
        }

        if (pedido == null || OffsetDateTime.now().isAfter(pedido.getExpiraEm())) {
            // --- O BCRYPT É LENTO; SEM ISTO, "SEM PEDIDO" RESPONDERIA MAIS RÁPIDO QUE "CÓDIGO ERRADO" ---
            passwordEncoder.matches(codigo, passwordEncoder.encode(codigo));

            throw new BusinessException(MENSAGEM_CODIGO_INVALIDO);
        }

        if (!passwordEncoder.matches(codigo, pedido.getCodigoHash())) {
            registrarErro(pedido);

            throw new BusinessException(MENSAGEM_CODIGO_INVALIDO);
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            invalidarPedidosDeRecuperacaoComponent.invalidarPedidosPendentes(usuario);

            throw new BusinessException(MENSAGEM_CODIGO_INVALIDO);
        }

        usuario.setSenha(passwordEncoder.encode(params.getNovaSenha()));
        usuario.merge();

        // --- QUEM PERDEU A SENHA PODE TER PERDIDO UMA SESSÃO ABERTA TAMBÉM: TODAS SÃO ENCERRADAS ---
        revogarRefreshTokensDoUsuarioComponent.revogarTodosRefreshTokensUsuario(usuario);
        invalidarPedidosDeRecuperacaoComponent.invalidarPedidosPendentes(usuario);
    }

    // --- SÓ O PEDIDO MAIS RECENTE E AINDA NÃO CONSUMIDO VALE ---
    private PedidoRecuperacaoSenha buscarPedidoPendente(Usuario usuario) {
        List<PedidoRecuperacaoSenha> pendentes = em()
                .createQuery("select p from PedidoRecuperacaoSenha p where p.usuario = :usuario and p.consumidoEm is null order by p.solicitadoEm desc",
                        PedidoRecuperacaoSenha.class)
                .setParameter("usuario", usuario)
                .setMaxResults(1)
                .getResultList();

        if (pendentes.isEmpty()) {
            return null;
        }

        return pendentes.get(0);
    }

    // --- CONTA O ERRO E, NO LIMITE, INVALIDA O PEDIDO: DAÍ EM DIANTE É PRECISO SOLICITAR UM CÓDIGO NOVO ---
    private void registrarErro(PedidoRecuperacaoSenha pedido) {
        pedido.setTentativas(pedido.getTentativas() + 1);

        if (pedido.getTentativas() >= MAX_ERROS_DO_CODIGO) {
            pedido.setConsumidoEm(OffsetDateTime.now());
        }

        pedido.merge();
    }
}
