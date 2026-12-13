package be.smc.education.mystage.infrastructure.config;

import be.smc.education.mystage.application.service.JobAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableScheduling
public class JobAlertScheduler {

    /** Horloge belge : les envois se font à heure fixe, heure de Bruxelles. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Europe/Brussels"));
    }

    @Slf4j
    @Component
    @RequiredArgsConstructor
    @ConditionalOnProperty(name = "app.alerts.enabled", havingValue = "true", matchIfMissing = true)
    static class Runner {

        private final JobAlertService jobAlertService;

        /** Par défaut chaque jour à 8h (heure de Bruxelles). */
        @Scheduled(cron = "${app.alerts.cron:0 0 8 * * *}", zone = "Europe/Brussels")
        public void run() {
            int sent = jobAlertService.sendDueAlerts();
            log.info("Alertes e-mail : {} e-mail(s) envoyé(s)", sent);
        }
    }
}
