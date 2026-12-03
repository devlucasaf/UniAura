package erp.uniaura.infra.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    // --- VALIDA E GRAVA O ARQUIVO NA CATEGORIA INFORMADA E DEVOLVE O CAMINHO QUE FICA NO BANCO ---
    String store(MultipartFile file, String subDir);

    // --- APAGA O ARQUIVO ---
    void delete(String url);

    // --- ABRE O ARQUIVO GRAVADO PARA DOWNLOAD ---
    Resource carregar(String url);
}
