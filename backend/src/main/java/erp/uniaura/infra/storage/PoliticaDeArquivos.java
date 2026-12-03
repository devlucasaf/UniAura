package erp.uniaura.infra.storage;

import cloudsupport.services.BusinessException;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PoliticaDeArquivos {

    private static final long   MB = 1024L * 1024L;
    private static final int    BYTES_DA_ASSINATURA = 16;
    private static final int    BYTES_DO_TEXTO = 8192;

    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-'};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] ZIP = {'P', 'K', 0x03, 0x04};
    private static final byte[] OFFICE_ANTIGO = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};

    // --- REGRA DE EXTENSÕES E TAMANHO MÁXIMO POR CATEGORIA ---
    public record Regra(Set<String> extensoes, long tamanhoMaximoEmBytes) {
    }

    private static final Set<String> IMAGENS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> OFFICE = Set.of("pdf", "doc", "docx", "xls", "xlsx", "ppt",
            "pptx", "odt", "ods", "odp", "txt", "zip");

    private static final Map<String, Regra> REGRAS = Map.of(
            "documentos-alunos", new Regra(Set.of("pdf", "jpg", "jpeg", "png"), 10 * MB),
            "biblioteca/capas", new Regra(Set.of("jpg", "jpeg", "png", "webp"), 5 * MB),
            "materiais", new Regra(uniao(OFFICE, IMAGENS), 25 * MB),
            "atividades/entregas", new Regra(uniao(OFFICE, IMAGENS), 25 * MB),
            "entregas-tcc", new Regra(Set.of("pdf", "doc", "docx", "zip"), 50 * MB),
            "relatorios-estagio", new Regra(Set.of("pdf", "jpg", "jpeg", "png"), 10 * MB)
    );

    // --- CONSTRUTOR PRIVADO PARA CLASSE UTILITÁRIA ---
    private PoliticaDeArquivos() {
    }

    // --- UNE DOIS CONJUNTOS DE EXTENSÕES SEM REPETIÇÃO ---
    private static Set<String> uniao(Set<String> a, Set<String> b) {
        Set<String> resultado = new java.util.HashSet<>(a);

        resultado.addAll(b);

        return Set.copyOf(resultado);
    }

    // --- VALIDA O ARQUIVO PARA A CATEGORIA E DEVOLVE A EXTENSÃO NORMALIZADA ---
    public static String validar(String categoria, MultipartFile arquivo) {
        if (categoria == null) {
            throw new BusinessException("Tipo de armazenamento não permitido.");
        }

        Regra regra = REGRAS.get(categoria);

        if (regra == null) {
            throw new BusinessException("Tipo de armazenamento não permitido.");
        }

        if (arquivo.getSize() > regra.tamanhoMaximoEmBytes()) {
            throw new BusinessException("O arquivo excede o tamanho máximo de " + (regra.tamanhoMaximoEmBytes() / MB) + " MB.");
        }

        String extensao = extensaoDe(arquivo.getOriginalFilename());

        if (!regra.extensoes().contains(extensao)) {
            throw new BusinessException("Tipo de arquivo não permitido. Aceitos: " + String.join(", ",
                    regra.extensoes().stream().sorted().toList()) + ".");
        }

        if (!conteudoCombinaComAExtensao(arquivo, extensao)) {
            throw new BusinessException("O conteúdo do arquivo não corresponde à extensão ." + extensao + ".");
        }

        return extensao;
    }

    // --- EXTENSÃO DO ÚLTIMO PONTO DO NOME ---
    public static String extensaoDe(String nome) {
        if (nome == null) {
            return "";
        }

        int ponto = nome.lastIndexOf('.');

        if (ponto < 0 || ponto == nome.length() - 1) {
            return "";
        }

        return nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }

    // --- TIPO DE CONTEÚDO DEVOLVIDO NO DOWNLOAD ---
    public static String tipoDeConteudo(String extensao) {
        return switch (extensao) {
            case "pdf" -> "application/pdf";
            case "jpg" -> "image/jpeg";
            case "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "txt" -> "text/plain; charset=UTF-8";
            default -> "application/octet-stream";
        };
    }

    // --- CONFERE SE O CONTEÚDO REAL DO ARQUIVO BATE COM A EXTENSÃO ---
    private static boolean conteudoCombinaComAExtensao(MultipartFile arquivo, String extensao) {
        try (InputStream entrada = arquivo.getInputStream()) {
            if (extensao.equals("txt")) {
                return arquivoSemByteNulo(entrada.readNBytes(BYTES_DO_TEXTO));
            }

            byte[] inicio = entrada.readNBytes(BYTES_DA_ASSINATURA);

            return switch (extensao) {
                case "pdf" -> comecaCom(inicio, PDF);
                case "jpg" -> comecaCom(inicio, JPEG);
                case "jpeg" -> comecaCom(inicio, JPEG);
                case "png" -> comecaCom(inicio, PNG);
                case "webp" -> arquivoEhWebp(inicio);
                case "zip" -> comecaCom(inicio, ZIP);
                case "docx" -> comecaCom(inicio, ZIP);
                case "xlsx" -> comecaCom(inicio, ZIP);
                case "pptx" -> comecaCom(inicio, ZIP);
                case "odt" -> comecaCom(inicio, ZIP);
                case "ods" -> comecaCom(inicio, ZIP);
                case "odp" -> comecaCom(inicio, ZIP);
                case "doc" -> comecaCom(inicio, OFFICE_ANTIGO);
                case "xls" -> comecaCom(inicio, OFFICE_ANTIGO);
                case "ppt" -> comecaCom(inicio, OFFICE_ANTIGO);
                default -> false;
            };
        } catch (IOException ex) {
            throw new BusinessException("Não foi possível ler o arquivo enviado.");
        }
    }

    // --- VERIFICA SE O CONTEÚDO COMEÇA COM A ASSINATURA ESPERADA ---
    private static boolean comecaCom(byte[] conteudo, byte[] assinatura) {
        return conteudo.length >= assinatura.length && Arrays.equals(Arrays.copyOf(conteudo, assinatura.length), assinatura);
    }

    // --- QUATRO BYTES DE TAMANHO E "WEBP" ---
    private static boolean arquivoEhWebp(byte[] conteudo) {
        return conteudo.length >= 12
                && comecaCom(conteudo, new byte[] {'R', 'I', 'F', 'F'})
                && conteudo[8] == 'W'
                && conteudo[9] == 'E'
                && conteudo[10] == 'B'
                && conteudo[11] == 'P';
    }

    // --- TEXTO PURO NÃO TEM BYTE NULO ---
    private static boolean arquivoSemByteNulo(byte[] conteudo) {
        for (byte b : conteudo) {
            if (b == 0) {
                return false;
            }
        }

        return true;
    }
}
