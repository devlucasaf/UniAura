package erp.uniaura.services.web.autenticacao.solicitarRecuperacaoDeSenha.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.infra.email.EmailService;
import erp.uniaura.persistence.entities.PedidoRecuperacaoSenha;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.autenticacao.InvalidarPedidosDeRecuperacaoComponent;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.usuario.ConsultarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SolicitarRecuperacaoDeSenhaServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private static final int VALIDADE_MINUTOS = 10;

    // --- 8 CARACTERES SEM OS QUE SE CONFUNDEM (0/O, 1/I): 32^8, CERCA DE 1,1 TRILHÃO DE CÓDIGOS ---
    private static final String ALFABETO_DO_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO_DO_CODIGO = 8;

    // --- A MESMA RESPOSTA PARA E-MAIL INEXISTENTE, DADOS ERRADOS OU PEDIDO CRIADO: NINGUÉM DESCOBRE SE UM E-MAIL TEM CADASTRO ---
    static final String MENSAGEM_NEUTRA = "Se os dados estiverem corretos, enviamos um código para o e-mail informado.";

    private final ConsultarUsuarioComponent consultarUsuarioComponent;
    private final InvalidarPedidosDeRecuperacaoComponent invalidarPedidosDeRecuperacaoComponent;
    private final LimitarRequisicoesComponent limitarRequisicoesComponent;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    // --- CONFERE E-MAIL, CPF E NASCIMENTO E, SE CONFEREM, ENVIA O CÓDIGO POR E-MAIL; A RESPOSTA É SEMPRE A MESMA ---
    public SolicitarRecuperacaoDeSenhaRetornoV1 solicitar(SolicitarRecuperacaoDeSenhaParamsV1 params) {
        String email = params.getEmail().trim().toLowerCase();

        // --- O LIMITE CONTA TODA SOLICITAÇÃO (CERTA OU ERRADA) E NUNCA É ZERADO POR UMA NOVA: POR IP E POR E-MAIL ---
        limitarRequisicoesComponent.limitarPorIp("solicitarRecuperacaoDeSenha", 10, Duration.ofHours(1));
        limitarRequisicoesComponent.limitarPorAlvo("solicitarRecuperacaoDeSenha", email, 5, Duration.ofHours(1));

        return executarEmTransacaoComponent.executar(() -> solicitarEmTransacao(params, email));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private SolicitarRecuperacaoDeSenhaRetornoV1 solicitarEmTransacao(SolicitarRecuperacaoDeSenhaParamsV1 params, String email) {
        Optional<Usuario> usuario = consultarUsuarioComponent.porEmail(email);

        if (usuario.isPresent() && dadosConferem(usuario.get(), params)) {
            criarPedidoEEnviar(usuario.get(), email);
        } else {
            // --- O BCRYPT É LENTO; SEM ISTO, "E-MAIL INEXISTENTE" RESPONDERIA MAIS RÁPIDO E REVELARIA QUEM TEM CADASTRO ---
            passwordEncoder.encode(gerarCodigo());
        }

        SolicitarRecuperacaoDeSenhaRetornoV1 retorno = new SolicitarRecuperacaoDeSenhaRetornoV1();

        retorno.setMensagem(MENSAGEM_NEUTRA);
        retorno.setValidadeMinutos(VALIDADE_MINUTOS);

        return retorno;
    }

    // --- SUBSTITUI QUALQUER PEDIDO ANTERIOR, GUARDA SÓ O HASH DO CÓDIGO E O ENVIA POR E-MAIL ---
    private void criarPedidoEEnviar(Usuario usuario, String email) {
        invalidarPedidosDeRecuperacaoComponent.invalidarPedidosPendentes(usuario);

        String codigo = gerarCodigo();
        OffsetDateTime agora = OffsetDateTime.now();

        PedidoRecuperacaoSenha pedido = new PedidoRecuperacaoSenha();

        pedido.setUsuario(usuario);
        pedido.setCodigoHash(passwordEncoder.encode(codigo));
        pedido.setSolicitadoEm(agora);
        pedido.setExpiraEm(agora.plusMinutes(VALIDADE_MINUTOS));
        pedido.setTentativas(0);
        pedido.persist();

        emailService.enviarCodigoDeRecuperacao(email, usuario.getNome(), codigo, VALIDADE_MINUTOS);
    }

    private String gerarCodigo() {
        StringBuilder codigo = new StringBuilder();

        for (int i = 0; i < TAMANHO_DO_CODIGO; i++) {
            codigo.append(ALFABETO_DO_CODIGO.charAt(random.nextInt(ALFABETO_DO_CODIGO.length())));
        }

        return codigo.toString();
    }

    // --- VERIFICA SE O USUÁRIO ESTÁ ATIVO E SE CPF E NASCIMENTO CONFEREM ---
    private boolean dadosConferem(Usuario usuario, SolicitarRecuperacaoDeSenhaParamsV1 params) {
        String cpfCadastrado = apenasDigitos(usuario.getCpf());

        return Boolean.TRUE.equals(usuario.getAtivo())
                && !cpfCadastrado.isEmpty()
                && cpfCadastrado.equals(apenasDigitos(params.getCpf()))
                && params.getDataNascimento().equals(usuario.getDataNascimento());
    }

    // --- REMOVE TUDO QUE NÃO FOR DÍGITO DO VALOR ---
    private String apenasDigitos(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.replaceAll("\\D", "");
    }
}
