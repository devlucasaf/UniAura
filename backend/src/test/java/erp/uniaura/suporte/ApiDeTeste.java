package erp.uniaura.suporte;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import org.junit.jupiter.api.Assertions;

import java.util.Map;

public class ApiDeTeste {

    private static final String PREFIXO = "/uniaura/";

    private final TestRestTemplate http;

    // --- INICIALIZA CLIENTE HTTP DE TESTE ---
    public ApiDeTeste(TestRestTemplate http) {
        this.http = http;
    }

    // --- ENVIA POST JSON COM TOKEN OPCIONAL ---
    public ResponseEntity<Map<String, Object>> post(String funcionalidade, Object corpo, String token) {
        HttpHeaders cabecalhos = new HttpHeaders();

        cabecalhos.setContentType(MediaType.APPLICATION_JSON);

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(PREFIXO + funcionalidade + ".v1", HttpMethod.POST, new HttpEntity<>(corpo, cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- ENVIA POST MULTIPART COM DADOS JSON ---
    public ResponseEntity<Map<String, Object>> postMultipart(String funcionalidade, Object dados, String token) {
        HttpHeaders cabecalhoDaParte = new HttpHeaders();

        cabecalhoDaParte.setContentType(MediaType.APPLICATION_JSON);

        MultiValueMap<String, Object> corpo = new LinkedMultiValueMap<>();

        corpo.add("dados", new HttpEntity<>(dados, cabecalhoDaParte));

        HttpHeaders cabecalhos = new HttpHeaders();

        cabecalhos.setContentType(MediaType.MULTIPART_FORM_DATA);

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(PREFIXO + funcionalidade + ".v1", HttpMethod.POST, new HttpEntity<>(corpo, cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- ENVIA POST MULTIPART COM DADOS JSON E UM ARQUIVO NA PARTE INFORMADA ---
    public ResponseEntity<Map<String, Object>> postMultipartComArquivo(String funcionalidade, Object dados, String parteDoArquivo,
            String nomeDoArquivo, byte[] conteudo, String token) {
        HttpHeaders cabecalhoDaParte = new HttpHeaders();

        cabecalhoDaParte.setContentType(MediaType.APPLICATION_JSON);

        MultiValueMap<String, Object> corpo = new LinkedMultiValueMap<>();

        corpo.add("dados", new HttpEntity<>(dados, cabecalhoDaParte));
        corpo.add(parteDoArquivo, new ByteArrayResource(conteudo) {
            @Override
            public String getFilename() {
                return nomeDoArquivo;
            }
        });

        HttpHeaders cabecalhos = new HttpHeaders();

        cabecalhos.setContentType(MediaType.MULTIPART_FORM_DATA);

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(PREFIXO + funcionalidade + ".v1", HttpMethod.POST, new HttpEntity<>(corpo, cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- LÊ UM CAMINHO QUALQUER E DEVOLVE O CORPO EM BYTES, COM TOKEN OPCIONAL ---
    public ResponseEntity<byte[]> baixar(String caminho, String token) {
        HttpHeaders cabecalhos = new HttpHeaders();

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        return http.exchange(caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), byte[].class);
    }

    // --- ENVIA GET SEM PARÂMETROS ---
    public ResponseEntity<Map<String, Object>> get(String funcionalidade, String token) {
        return get(funcionalidade, Map.of(), token);
    }

    // --- ENVIA GET COM PARÂMETROS DE CONSULTA ---
    public ResponseEntity<Map<String, Object>> get(String funcionalidade, Map<String, Object> parametros, String token) {
        HttpHeaders cabecalhos = new HttpHeaders();

        if (token != null) {
            cabecalhos.setBearerAuth(token);
        }

        UriComponentsBuilder uri = UriComponentsBuilder.fromPath(PREFIXO + funcionalidade + ".v1");

        parametros.forEach(uri::queryParam);

        return http.exchange(uri.build().toUriString(), HttpMethod.GET, new HttpEntity<>(cabecalhos),
                new ParameterizedTypeReference<>() { });
    }

    // --- AUTENTICA USUÁRIO E RETORNA TOKEN ---
    public String entrar(String email, String senha) {
        ResponseEntity<Map<String, Object>> resposta = post("autenticarUsuario",
                Map.of("email", email, "senha", senha), null);

        Assertions.assertEquals(HttpStatus.OK, resposta.getStatusCode());

        return (String) resposta.getBody().get("token");
    }
}
