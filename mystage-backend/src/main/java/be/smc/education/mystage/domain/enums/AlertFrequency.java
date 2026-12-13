package be.smc.education.mystage.domain.enums;

import java.time.Duration;

public enum AlertFrequency {
    DAILY(Duration.ofHours(23)),
    WEEKLY(Duration.ofDays(7).minusHours(1));

    /** Délai minimal entre deux envois (une heure de marge pour l'horaire du job). */
    private final Duration interval;

    AlertFrequency(Duration interval) {
        this.interval = interval;
    }

    public Duration interval() {
        return interval;
    }
}
