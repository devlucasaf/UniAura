package erp.uniaura.services.jobs.limparRegistrosDeRequisicao;

import cloudsupport.services.jobs.BaseSchedule;
import cloudsupport.services.jobs.Schedule;

import org.springframework.scheduling.annotation.Scheduled;

@Schedule
public class LimparRegistrosDeRequisicaoSchedule extends BaseSchedule {

    // --- DE HORA EM HORA ---
    @Scheduled(cron = "0 0 * * * *")
    public void executar() {
        runJob();
    }
}
