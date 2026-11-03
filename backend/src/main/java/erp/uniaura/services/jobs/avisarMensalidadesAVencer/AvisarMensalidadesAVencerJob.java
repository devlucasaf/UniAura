package erp.uniaura.services.jobs.avisarMensalidadesAVencer;

import cloudsupport.services.jobs.BaseJob;
import cloudsupport.services.jobs.Job;
import cloudsupport.services.jobs.JobParams;
import cloudsupport.services.jobs.RepeatStatus;

import erp.uniaura.services.common.financeiro.AvisarMensalidadesAVencerComponent;

import jakarta.inject.Inject;

@Job
public class AvisarMensalidadesAVencerJob extends BaseJob {

    @Inject
    private AvisarMensalidadesAVencerComponent avisarMensalidadesAVencerComponent;

    // --- AVISA AS MENSALIDADES QUE VENCEM EM 3 DIAS E FINALIZA O JOB ---
    @Override
    protected RepeatStatus execute(JobParams parameters, long sequence) {
        int quantidade = avisarMensalidadesAVencerComponent.avisar();

        if (quantidade > 0) {
            logger.info("Financeiro: {} aviso(s) de mensalidade a vencer enviados.", quantidade);
        }

        return RepeatStatus.FINISHED;
    }
}
