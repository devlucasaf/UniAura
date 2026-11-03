package erp.uniaura.services.common.seguranca;

import cloudsupport.services.BaseComponent;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class LimparRegistrosDeRequisicaoComponent extends BaseComponent {

    // --- AS JANELAS DE LIMITE SÃO DE NO MÁXIMO 1 HORA; REGISTROS COM MAIS DE 1 DIA NÃO SERVEM MAIS ---
    private static final long DIAS_DE_RETENCAO = 1;

    // --- APAGA OS REGISTROS ANTIGOS E DEVOLVE QUANTOS FORAM ---
    @Transactional
    public int limpar() {
        return em()
                .createQuery("delete from RegistroDeRequisicao r where r.criadoEm < :limite")
                .setParameter("limite", LocalDateTime.now().minusDays(DIAS_DE_RETENCAO))
                .executeUpdate();
    }
}
