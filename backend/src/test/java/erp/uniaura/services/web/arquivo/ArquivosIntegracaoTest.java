package erp.uniaura.services.web.arquivo;

import erp.uniaura.TesteDeIntegracao;
import erp.uniaura.persistence.entities.TipoUsuario;
import erp.uniaura.suporte.ApiDeTeste;
import erp.uniaura.suporte.CriadorDeCenario;
import erp.uniaura.suporte.CriadorDeCenario.AlunoCriado;
import erp.uniaura.suporte.CriadorDeCenario.ProfessorCriado;
import erp.uniaura.suporte.CriadorDeCenario.TurmaCriada;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

@TesteDeIntegracao
class ArquivosIntegracaoTest {

    private static final byte[] PDF = "%PDF-1.4 conteudo do documento".getBytes(StandardCharsets.UTF_8);
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private CriadorDeCenario cenario;

    private ApiDeTeste api;
    private AlunoCriado aluno;
    private AlunoCriado outroAluno;
    private ProfessorCriado professor;
    private TurmaCriada turma;
    private String tokenDoAluno;
    private String tokenDoOutroAluno;
    private String tokenDoProfessor;
    private String tokenDaSecretaria;

    // --- UM ALUNO NA TURMA DE UM PROFESSOR E OUTRO ALUNO SEM VÍNCULO NENHUM ---
    @BeforeEach
    void montarCenario() {
        api = new ApiDeTeste(http);
        aluno = cenario.criarAluno();
        outroAluno = cenario.criarAluno();
        professor = cenario.criarProfessor();
        turma = cenario.criarTurmaComDisciplina(professor, 30, true);

        tokenDaSecretaria = api.entrar(cenario.criarUsuario(TipoUsuario.SECRETARIA).email(), CriadorDeCenario.SENHA);
        tokenDoAluno = api.entrar(aluno.email(), CriadorDeCenario.SENHA);
        tokenDoOutroAluno = api.entrar(outroAluno.email(), CriadorDeCenario.SENHA);
        tokenDoProfessor = api.entrar(professor.email(), CriadorDeCenario.SENHA);

        Assertions.assertEquals(HttpStatus.OK, api.post("matricularAluno",
                Map.of("alunoUid", aluno.alunoUid(), "turmaUid", turma.turmaUid()), tokenDaSecretaria).getStatusCode());
    }

    // --- ENVIA UM DOCUMENTO DO ALUNO LOGADO ---
    private ResponseEntity<Map<String, Object>> enviarDocumento(String nome, byte[] conteudo) {
        return api.postMultipartComArquivo("enviarDocumentoDoAluno",
                Map.of("tipo", "RG"), "arquivo", nome, conteudo, tokenDoAluno);
    }

    // --- RECUPERA O CAMINHO GRAVADO DO DOCUMENTO ENVIADO ---
    private String caminhoDoDocumento(ResponseEntity<Map<String, Object>> envio) {
        Assertions.assertEquals(HttpStatus.OK, envio.getStatusCode());

        return cenario.consultar("select d.arquivoUrl from DocumentoAluno d where d.uid = ?1", String.class,
                ((Number) envio.getBody().get("uid")).longValue());
    }

    // --- BAIXA UM ARQUIVO PELO ENDPOINT AUTENTICADO ---
    private ResponseEntity<byte[]> baixar(String caminho, String token) {
        return api.baixar("/uniaura/baixarArquivo.v1?caminho=" + caminho, token);
    }

    // --- O CAMINHO DE ARQUIVO NÃO É MAIS PÚBLICO ---
    @Test
    void caminhoDeArquivoNaoEhMaisPublico() {
        String caminho = caminhoDoDocumento(enviarDocumento("rg.pdf", PDF));

        Assertions.assertFalse(api.baixar(caminho, null).getStatusCode().is2xxSuccessful(),
                "sem token não pode servir");
        Assertions.assertFalse(api.baixar(caminho, tokenDoAluno).getStatusCode().is2xxSuccessful(),
                "o caminho direto não serve mais, nem com token");
    }

    // --- DONO E SECRETARIA BAIXAM O DOCUMENTO COM CABEÇALHOS SEGUROS ---
    @Test
    void donoESecretariaBaixamODocumentoComCabecalhosSeguros() {
        String caminho = caminhoDoDocumento(enviarDocumento("rg.pdf", PDF));

        ResponseEntity<byte[]> doDono = baixar(caminho, tokenDoAluno);

        Assertions.assertEquals(HttpStatus.OK, doDono.getStatusCode());
        Assertions.assertArrayEquals(PDF, doDono.getBody());
        Assertions.assertTrue(doDono.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("attachment"));
        Assertions.assertTrue(doDono.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("rg.pdf"));
        Assertions.assertEquals("nosniff", doDono.getHeaders().getFirst("X-Content-Type-Options"));
        Assertions.assertEquals("application/pdf", doDono.getHeaders().getContentType().toString());

        Assertions.assertEquals(HttpStatus.OK, baixar(caminho, tokenDaSecretaria).getStatusCode());
    }

    // --- OUTRO ALUNO E PROFESSOR NÃO BAIXAM DOCUMENTO PESSOAL ---
    @Test
    void outroAlunoEProfessorNaoBaixamDocumentoPessoal() {
        String caminho = caminhoDoDocumento(enviarDocumento("rg.pdf", PDF));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar(caminho, tokenDoOutroAluno).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar(caminho, tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, baixar(caminho, null).getStatusCode());
    }

    // --- CAMINHO INVENTADO OU COM TRAVERSAL É RECUSADO ---
    @Test
    void caminhoInventadoOuComTraversalEhRecusado() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar("/files/documentos-alunos/nao-existe.pdf",
                tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar("/files/../application.properties",
                tokenDaSecretaria).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar("../../etc/passwd",
                tokenDaSecretaria).getStatusCode());
    }

    // --- MATERIAL DA TURMA SÓ É BAIXADO POR QUEM TEM VÍNCULO ---
    @Test
    void materialDaTurmaSoEhBaixadoPorQuemTemVinculo() {
        ResponseEntity<Map<String, Object>> criado = api.postMultipartComArquivo("cadastrarMaterial", Map.of(
                        "turmaDisciplinaUid", turma.turmaDisciplinaUid(), "titulo", "Apostila", "tipo", "PDF"),
                "arquivo", "apostila.pdf", PDF, tokenDoProfessor);

        Assertions.assertEquals(HttpStatus.OK, criado.getStatusCode());

        String caminho = cenario.consultar("select m.arquivoUrl from Material m where m.uid = ?1", String.class,
                ((Number) criado.getBody().get("uid")).longValue());

        Assertions.assertEquals(HttpStatus.OK, baixar(caminho, tokenDoAluno).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, baixar(caminho, tokenDoProfessor).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, baixar(caminho, tokenDoOutroAluno).getStatusCode());
    }

    // --- ACEITA PDF E IMAGEM DE VERDADE ---
    @Test
    void aceitaPdfEImagemDeVerdade() {
        Assertions.assertEquals(HttpStatus.OK, enviarDocumento("rg.pdf", PDF).getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, enviarDocumento("rg.png", PNG).getStatusCode());
    }

    // --- RECUSA EXTENSÃO NÃO PERMITIDA ---
    @Test
    void recusaExtensaoNaoPermitida() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("programa.exe", PDF).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento(
                "pagina.html", "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8)).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento(
                "desenho.svg", "<svg onload=alert(1)/>".getBytes(StandardCharsets.UTF_8)).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("sem-extensao", PDF).getStatusCode());
    }

    // --- RECUSA DUPLA EXTENSÃO E CONTEÚDO QUE NÃO COMBINA COM O NOME ---
    @Test
    void recusaDuplaExtensaoEConteudoQueNaoCombinaComANome() {
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("rg.pdf.exe", PDF).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento(
                "rg.pdf", "isto é só um texto".getBytes(StandardCharsets.UTF_8)).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("rg.pdf", PNG).getStatusCode());
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("rg.png", PDF).getStatusCode());
    }

    // --- RECUSA ARQUIVO MAIOR QUE O LIMITE DA CATEGORIA ---
    @Test
    void recusaArquivoMaiorQueOLimiteDaCategoria() {
        byte[] grande = new byte[11 * 1024 * 1024];

        System.arraycopy(PDF, 0, grande, 0, PDF.length);
        Arrays.fill(grande, PDF.length, grande.length, (byte) 'a');

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, enviarDocumento("rg.pdf", grande).getStatusCode());
    }

    // --- CADASTRA UM MATERIAL DO TIPO LINK E DEVOLVE O STATUS ---
    private HttpStatus cadastrarLink(String link) {
        return HttpStatus.valueOf(api.postMultipart("cadastrarMaterial", Map.of(
                        "turmaDisciplinaUid", turma.turmaDisciplinaUid(),
                        "titulo", "Link",
                        "tipo", "LINK",
                        "linkUrl", link), tokenDoProfessor)
                .getStatusCode().value());
    }

    // --- LINK DE MATERIAL SÓ ACEITA HTTP E HTTPS ---
    @Test
    void linkDeMaterialSoAceitaHttpEHttps() {
        Assertions.assertEquals(HttpStatus.OK, cadastrarLink("https://exemplo.com.br/aula"));
        Assertions.assertEquals(HttpStatus.OK, cadastrarLink("http://exemplo.com.br/aula"));

        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("javascript:alert(document.cookie)"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("data:text/html;base64,PHNjcmlwdD4="));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("file:///etc/passwd"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("ftp://exemplo.com.br/aula"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("//exemplo.com.br/aula"));
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, cadastrarLink("não é um link"));
    }
}
