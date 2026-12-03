package erp.uniaura.infra.storage;

import cloudsupport.services.BusinessException;

import jakarta.annotation.PostConstruct;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.storage", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final int TAMANHO_MAXIMO_DO_NOME = 80;
    private static final String MENSAGEM_NAO_ENCONTRADO = "Arquivo não encontrado.";

    private final StorageProperties properties;

    private Path baseDir;

    // --- CRIA O DIRETÓRIO BASE NO STARTUP SE AINDA NÃO EXISTIR ---
    @PostConstruct
    public void init() {
        try {
            baseDir = Paths.get(properties.getLocalStorage().getBasePath()).toAbsolutePath().normalize();

            Files.createDirectories(baseDir);

            log.info("LocalStorageService inicializado em: {}", baseDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível inicializar o diretório de storage local: " + ex.getMessage(), ex);
        }
    }

    // --- VALIDA E ARMAZENA O ARQUIVO E DEVOLVE O CAMINHO QUE FICA NO BANCO ---
    @Override
    public String store(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Arquivo enviado está vazio.");
        }

        String extensao = PoliticaDeArquivos.validar(subDir, file);
        String subDiretorio = sanitizeSubDir(subDir);
        String safeName = UUID.randomUUID() + "-" + nomeSeguro(file.getOriginalFilename()) + "." + extensao;

        try {
            Path dir = baseDir.resolve(subDiretorio).normalize();

            if (!dir.startsWith(baseDir)) {
                throw new BusinessException("Caminho de armazenamento inválido.");
            }

            Files.createDirectories(dir);

            Path target = dir.resolve(safeName);

            try (InputStream entrada = file.getInputStream()) {
                Files.copy(entrada, target, StandardCopyOption.REPLACE_EXISTING);
            }

            String url = properties.getLocalStorage().getPublicBaseUrl() + "/" + subDiretorio + "/" + safeName;

            apagarSeATransacaoDesfizer(url);

            return url;
        } catch (IOException ex) {
            log.error("Falha ao salvar arquivo no storage local", ex);

            throw new BusinessException("Falha ao salvar arquivo.");
        }
    }

    // --- REMOVE O ARQUIVO ---
    @Override
    public void delete(String url) {
        if (url == null || url.isBlank()) {
            return;
        }

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            apagarAgora(url);

            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apagarAgora(url);
            }
        });
    }

    // --- ABRE O ARQUIVO ---
    @Override
    public Resource carregar(String url) {
        Path alvo = resolver(url);

        if (alvo == null || !Files.isRegularFile(alvo) || !Files.isReadable(alvo)) {
            throw new BusinessException(MENSAGEM_NAO_ENCONTRADO);
        }

        return new FileSystemResource(alvo);
    }

    // --- SE A TRANSAÇÃO TERMINAR SEM COMMIT, O ARQUIVO RECÉM-GRAVADO NÃO TEM DONO NO BANCO E É APAGADO ---
    private void apagarSeATransacaoDesfizer(String url) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    apagarAgora(url);
                }
            }
        });
    }

    // --- APAGA O ARQUIVO DO DISCO AGORA, IGNORANDO CAMINHOS FORA DO STORAGE ---
    private void apagarAgora(String url) {
        Path alvo = resolver(url);

        if (alvo == null) {
            log.warn("Tentativa de apagar caminho fora do storage local: {}", url);

            return;
        }

        try {
            Files.deleteIfExists(alvo);
        } catch (IOException ex) {
            log.warn("Falha ao apagar arquivo {}: {}", url, ex.getMessage());
        }
    }

    // --- TRADUZ O CAMINHO DO BANCO PARA O ARQUIVO NO DISCO ---
    private Path resolver(String url) {
        String prefixo = properties.getLocalStorage().getPublicBaseUrl();

        if (url == null || !url.startsWith(prefixo + "/")) {
            return null;
        }

        String relativo = url.substring(prefixo.length()).replaceFirst("^/+", "");
        Path alvo = baseDir.resolve(relativo).normalize();

        if (!alvo.startsWith(baseDir)) {
            return null;
        }

        return alvo;
    }

    // --- NOME LEGÍVEL SEM A EXTENSÃO E SEM CARACTERES PERIGOSOS ---
    private String nomeSeguro(String nomeOriginal) {
        String nome = "arquivo";

        if (nomeOriginal != null) {
            nome = nomeOriginal;
        }

        String semCaminho = StringUtils.cleanPath(nome);
        int barra = Math.max(semCaminho.lastIndexOf('/'), semCaminho.lastIndexOf('\\'));

        if (barra >= 0) {
            semCaminho = semCaminho.substring(barra + 1);
        }

        int ponto = semCaminho.lastIndexOf('.');
        String semExtensao = semCaminho;

        if (ponto >= 0) {
            semExtensao = semCaminho.substring(0, ponto);
        }

        String base = semExtensao.replaceAll("[^A-Za-z0-9_-]", "_");

        if (base.isBlank()) {
            base = "arquivo";
        }

        if (base.length() > TAMANHO_MAXIMO_DO_NOME) {
            base = base.substring(0, TAMANHO_MAXIMO_DO_NOME);
        }

        return base;
    }

    // --- IMPEDE QUE subDir CONTENHA "../" OU CAMINHOS ABSOLUTOS ---
    private String sanitizeSubDir(String subDir) {
        if (subDir == null || subDir.isBlank()) {
            return "outros";
        }

        return subDir.replaceAll("[^A-Za-z0-9/_-]", "_").replaceAll("^/+", "");
    }
}
