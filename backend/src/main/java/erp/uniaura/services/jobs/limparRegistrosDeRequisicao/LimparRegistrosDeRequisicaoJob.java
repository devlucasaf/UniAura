package erp.uniaura.services.jobs.limparRegistrosDeRequisicao;

import cloudsupport.services.jobs.BaseJob;
import cloudsupport.services.jobs.Job;
import cloudsupport.services.jobs.JobParams;
import cloudsupport.services.jobs.RepeatStatus;

import erp.uniaura.services.common.seguranca.LimparRegistrosDeRequisicaoComponent;

import jakarta.inject.Inject;

@Job
public class LimparRegistrosDeRequisicaoJob extends BaseJob {

    @Inject
    private LimparRegistrosDeRequisicaoComponent limparRegistrosDeRequisicaoComponent;

    // --- APAGA OS REGISTROS DE LIMITE DE REQUISIÇÕES JÁ VENCIDOS E FINALIZA O JOB ---
    @Override
    protected RepeatStatus execute(JobParams parameters, long sequence) {
        int quantidade = limparRegistrosDeRequisicaoComponent.limpar();

        if (quantidade > 0) {
            logger.info("Segurança: {} registro(s) de requisição apagados.", quantidade);
        }

        return RepeatStatus.FINISHED;
    }
}
