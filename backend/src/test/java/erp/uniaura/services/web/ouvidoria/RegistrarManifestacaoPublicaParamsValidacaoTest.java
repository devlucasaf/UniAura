package erp.uniaura.services.web.ouvidoria;

import erp.uniaura.persistence.entities.TipoManifestacao;
import erp.uniaura.services.web.ouvidoria.registrarManifestacaoPublica.v1.RegistrarManifestacaoPublicaParamsV1;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Set;

class RegistrarManifestacaoPublicaParamsValidacaoTest {

    private static final String CPF_VALIDO = "529.982.247-25";

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    // --- MONTA UM CONJUNTO DE PARÂMETROS VÁLIDOS PARA OS TESTES ---
    private RegistrarManifestacaoPublicaParamsV1 valido() {
        RegistrarManifestacaoPublicaParamsV1 params = new RegistrarManifestacaoPublicaParamsV1();

        params.setNome("Maria da Silva");
        params.setCpf(CPF_VALIDO);
        params.setEmail("maria@exemplo.com");
        params.setTelefone("74999998888");
        params.setTipo(TipoManifestacao.ELOGIO);
        params.setMensagem("O atendimento da biblioteca foi excelente.");

        return params;
    }

    // --- VERIFICA SE A VALIDAÇÃO RECLAMOU DE UM CAMPO ESPECÍFICO ---
    private boolean reclamaDoCampo(Set<ConstraintViolation<RegistrarManifestacaoPublicaParamsV1>> violacoes, String campo) {
        return violacoes.stream().anyMatch(violacao -> violacao.getPropertyPath().toString().equals(campo));
    }

    // --- PARÂMETROS COMPLETOS SÃO ACEITOS ---
    @Test
    void paramsCompletosSaoAceitos() {
        Assertions.assertTrue(validador.validate(valido()).isEmpty());
    }

    // --- NOME EM BRANCO É RECUSADO ---
    @Test
    void nomeEmBrancoEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setNome("  ");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "nome"));
    }

    // --- CPF COM DÍGITO VERIFICADOR ERRADO É RECUSADO ---
    @Test
    void cpfComDigitoVerificadorErradoEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setCpf("529.982.247-26");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "cpf"));
    }

    // --- E-MAIL INVÁLIDO É RECUSADO ---
    @Test
    void emailInvalidoEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setEmail("maria-sem-arroba");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "email"));
    }

    // --- TELEFONE COM PONTUAÇÃO É RECUSADO ---
    @Test
    void telefoneComPontuacaoEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setTelefone("(74) 99999-8888");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "telefone"));
    }

    // --- TELEFONE COM NOVE DÍGITOS É RECUSADO ---
    @Test
    void telefoneComNoveDigitosEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setTelefone("749999988");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "telefone"));
    }

    // --- TIPO AUSENTE É RECUSADO ---
    @Test
    void tipoAusenteEhRecusado() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setTipo(null);

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "tipo"));
    }

    // --- MENSAGEM CURTA É RECUSADA ---
    @Test
    void mensagemCurtaEhRecusada() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setMensagem("curta");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "mensagem"));
    }

    // --- MENSAGEM DE VINTE MIL CARACTERES É ACEITA ---
    @Test
    void mensagemDeVinteMilCaracteresEhAceita() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setMensagem("a".repeat(20000));

        Assertions.assertTrue(validador.validate(params).isEmpty());
    }

    // --- MENSAGEM COM MAIS DE VINTE MIL CARACTERES É RECUSADA ---
    @Test
    void mensagemComMaisDeVinteMilCaracteresEhRecusada() {
        RegistrarManifestacaoPublicaParamsV1 params = valido();

        params.setMensagem("a".repeat(20001));

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "mensagem"));
    }
}
