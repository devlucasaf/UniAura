package erp.uniaura.infra.storage;

import cloudsupport.services.BusinessException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class LocalStorageServiceTest {

    private static final byte[] PDF = "%PDF-1.4 teste".getBytes(StandardCharsets.UTF_8);

    @TempDir
    Path pasta;

    private LocalStorageService storage;

    // --- CRIA O SERVIÇO APONTANDO PARA UMA PASTA TEMPORÁRIA ---
    @BeforeEach
    void preparar() {
        StorageProperties propriedades = new StorageProperties();

        propriedades.getLocalStorage().setBasePath(pasta.toString());

        storage = new LocalStorageService(propriedades);
        storage.init();
    }

    // --- LIMPA A SINCRONIZAÇÃO DE TRANSAÇÃO AO FINAL DE CADA TESTE ---
    @AfterEach
    void limpar() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // --- MONTA UM ARQUIVO PDF FALSO PARA OS TESTES ---
    private MockMultipartFile pdf(String nome) {
        return new MockMultipartFile("arquivo", nome, "application/pdf", PDF);
    }

    // --- SIMULA O FIM DA TRANSAÇÃO: CHAMA OS GANCHOS REGISTRADOS COMO O SPRING FARIA ---
    private void terminarTransacao(int status) {
        List<TransactionSynchronization> sincronizacoes = TransactionSynchronizationManager.getSynchronizations();

        if (status == TransactionSynchronization.STATUS_COMMITTED) {
            sincronizacoes.forEach(TransactionSynchronization::afterCommit);
        }

        sincronizacoes.forEach(sincronizacao -> sincronizacao.afterCompletion(status));
    }

    // --- TRADUZ A URL PÚBLICA PARA O CAMINHO REAL NO DISCO ---
    private Path arquivoGravado(String url) {
        return pasta.resolve(url.substring("/files/".length()));
    }

    // --- GRAVA SEM TRANSAÇÃO E O NOME FICA SEGURO ---
    @Test
    void gravaSemTransacaoENomeFicaSeguro() {
        String url = storage.store(pdf("../../meu relatório final.PDF"), "documentos-alunos");

        Assertions.assertTrue(url.startsWith("/files/documentos-alunos/"));
        Assertions.assertTrue(url.endsWith(".pdf"), "a extensão validada vai em minúsculas");
        Assertions.assertFalse(url.contains(".."));
        Assertions.assertFalse(url.contains(" "));
        Assertions.assertTrue(Files.exists(arquivoGravado(url)));
    }

    // --- ARQUIVO GRAVADO EM TRANSAÇÃO DESFEITA É APAGADO ---
    @Test
    void arquivoGravadoEmTransacaoDesfeitaEhApagado() {
        TransactionSynchronizationManager.initSynchronization();

        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        Assertions.assertTrue(Files.exists(arquivoGravado(url)));

        terminarTransacao(TransactionSynchronization.STATUS_ROLLED_BACK);

        Assertions.assertFalse(Files.exists(arquivoGravado(url)), "rollback não pode deixar arquivo órfão");
    }

    // --- ARQUIVO GRAVADO EM TRANSAÇÃO CONFIRMADA PERMANECE ---
    @Test
    void arquivoGravadoEmTransacaoConfirmadaPermanece() {
        TransactionSynchronizationManager.initSynchronization();

        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        terminarTransacao(TransactionSynchronization.STATUS_COMMITTED);

        Assertions.assertTrue(Files.exists(arquivoGravado(url)));
    }

    // --- REMOÇÃO EM TRANSAÇÃO SÓ ACONTECE APÓS O COMMIT ---
    @Test
    void remocaoEmTransacaoSoAcontecePosCommit() {
        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        TransactionSynchronizationManager.initSynchronization();

        storage.delete(url);

        Assertions.assertTrue(Files.exists(arquivoGravado(url)), "antes do commit o arquivo continua, o banco ainda o usa");

        terminarTransacao(TransactionSynchronization.STATUS_COMMITTED);

        Assertions.assertFalse(Files.exists(arquivoGravado(url)));
    }

    // --- REMOÇÃO EM TRANSAÇÃO DESFEITA PRESERVA O ARQUIVO ---
    @Test
    void remocaoEmTransacaoDesfeitaPreservaOArquivo() {
        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        TransactionSynchronizationManager.initSynchronization();

        storage.delete(url);
        terminarTransacao(TransactionSynchronization.STATUS_ROLLED_BACK);

        Assertions.assertTrue(Files.exists(arquivoGravado(url)), "se o banco desfez, o arquivo ainda é referenciado");
    }

    // --- REMOÇÃO SEM TRANSAÇÃO APAGA NA HORA ---
    @Test
    void remocaoSemTransacaoApagaNaHora() {
        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        storage.delete(url);

        Assertions.assertFalse(Files.exists(arquivoGravado(url)));
    }

    // --- CAMINHO FORA DA ÁREA DE ARMAZENAMENTO NÃO APAGA NEM CARREGA ---
    @Test
    void caminhoForaDaAreaDeArmazenamentoNaoApagaNemCarrega() throws IOException {
        Path fora = Files.createTempFile("fora", ".pdf");

        try {
            storage.delete("/files/../" + fora.getFileName());
            storage.delete(fora.toString());

            Assertions.assertTrue(Files.exists(fora));
            Assertions.assertThrows(BusinessException.class, () -> storage.carregar("/files/../" + fora.getFileName()));
            Assertions.assertThrows(BusinessException.class, () -> storage.carregar(fora.toString()));
        } finally {
            Files.deleteIfExists(fora);
        }
    }

    // --- CARREGA O ARQUIVO GRAVADO CORRETAMENTE ---
    @Test
    void carregaOArquivoGravado() throws IOException {
        String url = storage.store(pdf("a.pdf"), "documentos-alunos");

        Assertions.assertArrayEquals(PDF, storage.carregar(url).getInputStream().readAllBytes());
    }

    // --- CATEGORIA DESCONHECIDA É RECUSADA ---
    @Test
    void categoriaDesconhecidaEhRecusada() {
        Assertions.assertThrows(BusinessException.class, () -> storage.store(pdf("a.pdf"), "../fora"));
        Assertions.assertThrows(BusinessException.class, () -> storage.store(pdf("a.pdf"), null));
    }
}
