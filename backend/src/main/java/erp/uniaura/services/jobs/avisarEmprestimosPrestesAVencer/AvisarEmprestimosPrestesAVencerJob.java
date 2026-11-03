package erp.uniaura.services.jobs.avisarEmprestimosPrestesAVencer;

import cloudsupport.services.jobs.BaseJob;
import cloudsupport.services.jobs.Job;
import cloudsupport.services.jobs.JobParams;
import cloudsupport.services.jobs.RepeatStatus;

import erp.uniaura.services.common.biblioteca.AvisarEmprestimosPrestesAVencerComponent;

import jakarta.inject.Inject;

@Job
public class AvisarEmprestimosPrestesAVencerJob extends BaseJob {

    @Inject
    private AvisarEmprestimosPrestesAVencerComponent avisarEmprestimosPrestesAVencerComponent;

    // --- AVISA OS EMPRÉSTIMOS QUE VENCEM EM 2 DIAS E FINALIZA O JOB ---
    @Override
    protected RepeatStatus execute(JobParams parameters, long sequence) {
        int quantidade = avisarEmprestimosPrestesAVencerComponent.avisar();

        if (quantidade > 0) {
            logger.info("Biblioteca: {} aviso(s) de devolução enviados.", quantidade);
        }

        return RepeatStatus.FINISHED;
    }
}
