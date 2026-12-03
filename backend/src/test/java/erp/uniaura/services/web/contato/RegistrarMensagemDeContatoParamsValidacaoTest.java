package erp.uniaura.services.web.contato;

import erp.uniaura.services.web.contato.registrarMensagemDeContato.v1.RegistrarMensagemDeContatoParamsV1;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Set;

class RegistrarMensagemDeContatoParamsValidacaoTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    // --- MONTA UM CONJUNTO DE PARÂMETROS VÁLIDOS PARA OS TESTES ---
    private RegistrarMensagemDeContatoParamsV1 valido() {
        RegistrarMensagemDeContatoParamsV1 params = new RegistrarMensagemDeContatoParamsV1();

        params.setNome("Maria da Silva");
        params.setEmail("maria@exemplo.com");
        params.setTelefone("");
        params.setAssunto("FINANCEIRO");
        params.setMensagem("Gostaria de negociar a mensalidade de março.");

        return params;
    }

    // --- VERIFICA SE A VALIDAÇÃO RECLAMOU DE UM CAMPO ESPECÍFICO ---
    private boolean reclamaDoCampo(Set<ConstraintViolation<RegistrarMensagemDeContatoParamsV1>> violacoes, String campo) {
        return violacoes.stream().anyMatch(violacao -> violacao.getPropertyPath().toString().equals(campo));
    }

    // --- PARÂMETROS COMPLETOS SÃO ACEITOS ---
    @Test
    void paramsCompletosSaoAceitos() {
        Assertions.assertTrue(validador.validate(valido()).isEmpty());
    }

    // --- TELEFONE É OPCIONAL ---
    @Test
    void telefoneEhOpcional() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setTelefone(null);

        Assertions.assertTrue(validador.validate(params).isEmpty());
    }

    // --- NOME COM MENOS DE CINCO CARACTERES É RECUSADO ---
    @Test
    void nomeComMenosDeCincoCaracteresEhRecusado() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setNome("Ana");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "nome"));
    }

    // --- ASSUNTO FORA DA LISTA É RECUSADO ---
    @Test
    void assuntoForaDaListaEhRecusado() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setAssunto("HACKER");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "assunto"));
    }

    // --- MENSAGEM COM MENOS DE VINTE CARACTERES É RECUSADA ---
    @Test
    void mensagemComMenosDeVinteCaracteresEhRecusada() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setMensagem("muito curta");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "mensagem"));
    }

    // --- MENSAGEM COM MAIS DE CINCO MIL CARACTERES É RECUSADA ---
    @Test
    void mensagemComMaisDeCincoMilCaracteresEhRecusada() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setMensagem("a".repeat(5001));

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "mensagem"));
    }

    // --- E-MAIL INVÁLIDO É RECUSADO ---
    @Test
    void emailInvalidoEhRecusado() {
        RegistrarMensagemDeContatoParamsV1 params = valido();

        params.setEmail("sem-arroba");

        Assertions.assertTrue(reclamaDoCampo(validador.validate(params), "email"));
    }
}
