package erp.uniaura.services.web.preMatricula.confirmarPreMatricula.v1;

import cloudsupport.services.BaseService;
import cloudsupport.services.BusinessException;

import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.ConfirmacaoDeCadastro;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.GerarTokenDeConfirmacaoComponent;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConfirmarPreMatriculaServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    // --- UMA ÚNICA MENSAGEM PARA LINK INEXISTENTE, EXPIRADO OU JÁ USADO ---
    static final String MENSAGEM_LINK_INVALIDO = "Link inválido ou expirado. Faça o cadastro novamente para receber outro.";

    private final GerarTokenDeConfirmacaoComponent gerarTokenDeConfirmacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;

    // --- O LINK VÁLIDO ATIVA O ACESSO DO USUÁRIO E SÓ SERVE UMA VEZ ---
    public ConfirmarPreMatriculaRetornoV1 confirmar(ConfirmarPreMatriculaParamsV1 params) {
        limitarRequisicoesComponent.limitarPorIp("confirmarPreMatricula", 20, Duration.ofHours(1));

        return executarEmTransacaoComponent.executarConfirmandoMesmoQuandoNegocioRecusa(() -> confirmarEmTransacao(params));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private ConfirmarPreMatriculaRetornoV1 confirmarEmTransacao(ConfirmarPreMatriculaParamsV1 params) {
        List<ConfirmacaoDeCadastro> encontradas = em()
                .createQuery("select c from ConfirmacaoDeCadastro c join fetch c.usuario where c.tokenHash = :hash", ConfirmacaoDeCadastro.class)
                .setParameter("hash", gerarTokenDeConfirmacaoComponent.hashDe(params.getToken()))
                .getResultList();

        if (encontradas.isEmpty()) {
            throw new BusinessException(MENSAGEM_LINK_INVALIDO);
        }

        ConfirmacaoDeCadastro confirmacao = encontradas.get(0);

        if (confirmacao.getConsumidoEm() != null || OffsetDateTime.now().isAfter(confirmacao.getExpiraEm())) {
            throw new BusinessException(MENSAGEM_LINK_INVALIDO);
        }

        Usuario usuario = confirmacao.getUsuario();

        usuario.setAtivo(true);
        usuario.merge();

        confirmacao.setConsumidoEm(OffsetDateTime.now());
        confirmacao.merge();

        Aluno aluno = em()
                .createQuery("select a from Aluno a where a.usuario = :usuario", Aluno.class)
                .setParameter("usuario", usuario)
                .getSingleResult();

        ConfirmarPreMatriculaRetornoV1 retorno = new ConfirmarPreMatriculaRetornoV1();

        retorno.setNome(usuario.getNome());
        retorno.setEmail(usuario.getEmail());
        retorno.setMatriculaRA(aluno.getMatriculaRA());
        retorno.setCurso(aluno.getCurso());

        return retorno;
    }
}
