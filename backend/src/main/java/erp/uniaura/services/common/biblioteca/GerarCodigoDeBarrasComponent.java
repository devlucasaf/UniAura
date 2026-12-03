package erp.uniaura.services.common.biblioteca;

import cloudsupport.services.BaseComponent;

import erp.uniaura.services.common.concorrencia.ObterLockExclusivoComponent;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GerarCodigoDeBarrasComponent extends BaseComponent {

    private final ObterLockExclusivoComponent obterLockExclusivoComponent;
    // --- SORTEIA CÓDIGOS ATÉ ACHAR UM QUE AINDA NÃO ESTEJA EM USO POR OUTRO EXEMPLAR ---
    public String gerar() {
        String codigo;
        Long emUso;

        do {
            codigo = "EX" + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));

            obterLockExclusivoComponent.obter("uniaura:exemplar:codigo-de-barras:" + codigo);
            emUso = em()
                    .createQuery("select count(e) from Exemplar e where e.codigoBarras = :codigo", Long.class)
                    .setParameter("codigo", codigo)
                    .getSingleResult();
        } while (emUso > 0);

        return codigo;
    }
}
