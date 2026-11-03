package erp.uniaura.services.jobs.avisarMensalidadesAVencer;

import cloudsupport.services.jobs.BaseSchedule;
import cloudsupport.services.jobs.Schedule;

import org.springframework.scheduling.annotation.Scheduled;

@Schedule
public class AvisarMensalidadesAVencerSchedule extends BaseSchedule {

    // --- TODO DIA ÀS 8H30 ---
    @Scheduled(cron = "0 30 8 * * *")
    public void executar() {
        runJob();
    }
}
