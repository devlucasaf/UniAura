package erp.uniaura.services.web.preMatricula.realizarPreMatricula.v1;

import cloudsupport.services.BaseService;

import erp.uniaura.infra.email.EmailService;
import erp.uniaura.persistence.entities.Aluno;
import erp.uniaura.persistence.entities.ConfirmacaoDeCadastro;
import erp.uniaura.persistence.entities.StatusAluno;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.persistence.entities.Usuario;
import erp.uniaura.services.common.aluno.GerarMatriculaRAComponent;
import erp.uniaura.services.common.auditoria.RegistrarAuditoriaComponent;
import erp.uniaura.services.common.autenticacao.GerarTokenDeConfirmacaoComponent;
import erp.uniaura.services.common.autenticacao.GerarTokenDeConfirmacaoComponent.TokenGerado;
import erp.uniaura.services.common.seguranca.LimitarRequisicoesComponent;
import erp.uniaura.services.common.usuario.ConsultarUsuarioComponent;
import erp.uniaura.services.common.usuario.CriarUsuarioComponent;
import erp.uniaura.services.common.concorrencia.ExecutarEmTransacaoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RealizarPreMatriculaServiceV1 extends BaseService {

    private final ExecutarEmTransacaoComponent executarEmTransacaoComponent;
    private static final int VALIDADE_DO_LINK_EM_HORAS = 48;

    // --- A MESMA RESPOSTA PARA CADASTRO NOVO, E-MAIL OU CPF JÁ CADASTRADO E REENVIO: NINGUÉM DESCOBRE QUEM TEM CADASTRO ---
    static final String MENSAGEM_NEUTRA = "Recebemos o seu cadastro. Se os dados estiverem corretos, enviamos um link de confirmação "
            + "para o e-mail pessoal informado. O acesso só é ativado depois da confirmação.";

    private final LimitarRequisicoesComponent limitarRequisicoesComponent;
    private final ConsultarUsuarioComponent consultarUsuarioComponent;
    private final CriarUsuarioComponent criarUsuarioComponent;
    private final GerarMatriculaRAComponent gerarMatriculaRAComponent;
    private final GerarTokenDeConfirmacaoComponent gerarTokenDeConfirmacaoComponent;
    private final RegistrarAuditoriaComponent registrarAuditoriaComponent;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${uniaura.frontend.url}")
    private String urlDoFrontend;

    // --- CRIA O USUÁRIO INATIVO E O CADASTRO ACADÊMICO E ENVIA O LINK DE CONFIRMAÇÃO AO E-MAIL PESSOAL; O ACESSO SÓ ATIVA NA CONFIRMAÇÃO ---
    public RealizarPreMatriculaRetornoV1 realizar(RealizarPreMatriculaParamsV1 params) {
        String email = params.getEmail().trim().toLowerCase();
        String cpf = params.getCpf().replaceAll("\\D", "");

        // --- POR IP, POR E-MAIL E POR CPF: TROCAR DE IP NÃO ZERA O LIMITE DE QUEM TENTA O MESMO E-MAIL OU CPF ---
        limitarRequisicoesComponent.limitarPorIp("realizarPreMatricula", 5, Duration.ofHours(1));
        limitarRequisicoesComponent.limitarPorAlvo("realizarPreMatricula:email", email, 3, Duration.ofHours(1));
        limitarRequisicoesComponent.limitarPorAlvo("realizarPreMatricula:cpf", cpf, 3, Duration.ofHours(1));

        return executarEmTransacaoComponent.executar(() -> realizarEmTransacao(params, email, cpf));
    }

    // --- O TRABALHO EM SI, NUMA TRANSAÇÃO ABERTA SÓ DEPOIS DO LIMITE: O LIMITE USA TRANSAÇÃO PRÓPRIA (OUTRA CONEXÃO), E SE ESTE MÉTODO JÁ
    // ESTIVESSE DENTRO DE UMA TRANSAÇÃO, MUITAS REQUISIÇÕES AO MESMO TEMPO ESGOTARIAM O POOL DE CONEXÕES (VER ExecutarEmTransacaoComponent) ---
    private RealizarPreMatriculaRetornoV1 realizarEmTransacao(RealizarPreMatriculaParamsV1 params, String email, String cpf) {
        Optional<Usuario> porEmail = consultarUsuarioComponent.porEmail(email);

        if (porEmail.isPresent() || existeCpf(cpf)) {
            tratarCadastroExistente(porEmail, params);
        } else {
            criarCadastro(params, email, cpf);
        }

        RealizarPreMatriculaRetornoV1 retorno = new RealizarPreMatriculaRetornoV1();

        retorno.setMensagem(MENSAGEM_NEUTRA);
        retorno.setValidadeHoras(VALIDADE_DO_LINK_EM_HORAS);

        return retorno;
    }

    // --- NADA É CRIADO. SÓ SE O CADASTRO EXISTENTE AINDA ESTÁ AGUARDANDO CONFIRMAÇÃO O LINK É REENVIADO, AO E-MAIL PESSOAL JÁ GUARDADO (E NÃO AO DA REQUISIÇÃO) ---
    private void tratarCadastroExistente(Optional<Usuario> porEmail, RealizarPreMatriculaParamsV1 params) {
        // --- O BCRYPT É LENTO; SEM ISTO, "JÁ EXISTE" RESPONDERIA MAIS RÁPIDO QUE "CRIADO" E REVELARIA QUEM TEM CADASTRO ---
        passwordEncoder.encode(params.getSenha());

        if (porEmail.isEmpty() || Boolean.TRUE.equals(porEmail.get().getAtivo())) {
            return;
        }

        Usuario usuario = porEmail.get();

        List<Aluno> alunos = em()
                .createQuery("select a from Aluno a where a.usuario = :usuario", Aluno.class)
                .setParameter("usuario", usuario)
                .getResultList();

        Long pendentes = em()
                .createQuery("select count(c) from ConfirmacaoDeCadastro c where c.usuario = :usuario and c.consumidoEm is null", Long.class)
                .setParameter("usuario", usuario)
                .getSingleResult();

        if (alunos.isEmpty() || pendentes == 0 || alunos.get(0).getEmailPessoal() == null) {
            return;
        }

        enviarLinkDeConfirmacao(usuario, alunos.get(0).getEmailPessoal());
    }

    private void criarCadastro(RealizarPreMatriculaParamsV1 params, String email, String cpf) {
        Usuario usuario = criarUsuarioComponent.criar(params.getNome(), email, params.getSenha(), cpf,
                params.getTelefone(), params.getDataNascimento(), false, TipoUsuario.ALUNO);

        Aluno aluno = new Aluno();

        aluno.setUsuario(usuario);
        aluno.setMatriculaRA(gerarMatriculaRAComponent.gerar());
        aluno.setDataIngresso(LocalDate.now());
        aluno.setStatus(StatusAluno.ATIVO);
        aluno.setCurso(params.getCurso());
        aluno.setTurno(params.getTurno());
        aluno.setEmailPessoal(params.getEmailPessoal());
        aluno.setNomePai(params.getNomePai());
        aluno.setNomeMae(params.getNomeMae());
        aluno.setSexo(params.getSexo());
        aluno.setEstadoCivil(params.getEstadoCivil());
        aluno.setMunicipioNascimento(params.getMunicipioNascimento());
        aluno.setCidade(params.getCidade());
        aluno.setEstado(params.getEstado());
        aluno.setNacionalidade(params.getNacionalidade());
        aluno.setDocumentoNumero(params.getDocumentoNumero());
        aluno.setDocumentoOrgaoEmissor(params.getDocumentoOrgaoEmissor());
        aluno.setUfExpedicaoIdentidade(params.getUfExpedicaoIdentidade());
        aluno.setDataExpedicaoIdentidade(params.getDataExpedicaoIdentidade());
        aluno.setNumeroTituloEleitor(params.getNumeroTituloEleitor());
        aluno.setNumeroZonaEleitoral(params.getNumeroZonaEleitoral());
        aluno.setUfZonaEleitoral(params.getUfZonaEleitoral());
        aluno.setNumeroCertificadoReservista(params.getNumeroCertificadoReservista());
        aluno.setOrgaoEmissorCertificadoReservista(params.getOrgaoEmissorCertificadoReservista());
        aluno.setUfReservista(params.getUfReservista());
        aluno.setTipoEndereco(params.getTipoEndereco());
        aluno.setEnderecoBairro(params.getEnderecoBairro());
        aluno.setEnderecoLogradouro(params.getEnderecoLogradouro());
        aluno.setEnderecoNumero(params.getEnderecoNumero());
        aluno.setEnderecoComplemento(params.getEnderecoComplemento());
        aluno.setEnderecoCep(params.getEnderecoCep());
        aluno.setTelefoneEmergencia(params.getTelefoneEmergencia());
        aluno.setEnderecoUf(params.getEnderecoUf());
        aluno.setTipoSanguineo(params.getTipoSanguineo());
        aluno.setInstituicaoOrigem(params.getInstituicaoOrigem());
        aluno.setTipoEscolaEnsinoMedio(params.getTipoEscolaEnsinoMedio());
        aluno.setNomeInstituicaoConclusao(params.getNomeInstituicaoConclusao());
        aluno.setMesConclusaoEnsinoMedio(params.getMesConclusaoEnsinoMedio());
        aluno.setAnoConclusaoEnsinoMedio(params.getAnoConclusaoEnsinoMedio());
        aluno.setRacaEtnia(params.getRacaEtnia());
        aluno.setPublicoAlvoEducacaoEspecial(Boolean.TRUE.equals(params.getPublicoAlvoEducacaoEspecial()));
        aluno.setCanhoto(Boolean.TRUE.equals(params.getCanhoto()));
        aluno.setNecessitaAcompanhamentoInstitucional(Boolean.TRUE.equals(params.getNecessitaAcompanhamentoInstitucional()));
        aluno.persist();

        registrarAuditoriaComponent.registrar(usuario, "CADASTRO_PUBLICO", "Aluno", aluno.getId(),
                "Pré-matrícula pública (aguardando confirmação) para o curso " + aluno.getCurso());

        enviarLinkDeConfirmacao(usuario, params.getEmailPessoal());
    }

    // --- SÓ O LINK MAIS RECENTE VALE: OS ANTERIORES SÃO CONSUMIDOS ---
    private void enviarLinkDeConfirmacao(Usuario usuario, String emailPessoal) {
        OffsetDateTime agora = OffsetDateTime.now();

        em()
                .createQuery("update ConfirmacaoDeCadastro c set c.consumidoEm = :agora where c.usuario = :usuario and c.consumidoEm is null")
                .setParameter("agora", agora)
                .setParameter("usuario", usuario)
                .executeUpdate();

        TokenGerado gerado = gerarTokenDeConfirmacaoComponent.gerarTokenConfirmacao();

        ConfirmacaoDeCadastro confirmacao = new ConfirmacaoDeCadastro();

        confirmacao.setUsuario(usuario);
        confirmacao.setTokenHash(gerado.hash());
        confirmacao.setSolicitadoEm(agora);
        confirmacao.setExpiraEm(agora.plusHours(VALIDADE_DO_LINK_EM_HORAS));
        confirmacao.persist();

        String link = urlDoFrontend + "/seguranca/confirmar-cadastro?token=" + gerado.token();

        emailService.enviarConfirmacaoDeCadastro(emailPessoal, usuario.getNome(), link, VALIDADE_DO_LINK_EM_HORAS);
    }

    // --- O CPF PODE ESTAR GRAVADO SÓ COM DÍGITOS OU FORMATADO (CADASTROS ANTIGOS) ---
    private boolean existeCpf(String cpfSoDigitos) {
        String formatado = cpfSoDigitos.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");

        Long total = em()
                .createQuery("select count(u) from Usuario u where u.cpf = :digitos or u.cpf = :formatado", Long.class)
                .setParameter("digitos", cpfSoDigitos)
                .setParameter("formatado", formatado)
                .getSingleResult();

        return total > 0;
    }
}
