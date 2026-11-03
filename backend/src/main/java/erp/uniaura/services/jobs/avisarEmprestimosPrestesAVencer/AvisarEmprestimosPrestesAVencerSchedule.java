package erp.uniaura.services.jobs.avisarEmprestimosPrestesAVencer;

import cloudsupport.services.jobs.BaseSchedule;
import cloudsupport.services.jobs.Schedule;

import org.springframework.scheduling.annotation.Scheduled;

@Schedule
public class AvisarEmprestimosPrestesAVencerSchedule extends BaseSchedule {

    // --- TODO DIA ÀS 8H ---
    @Scheduled(cron = "0 0 8 * * *")
    public void executar() {
        runJob();
    }
}
