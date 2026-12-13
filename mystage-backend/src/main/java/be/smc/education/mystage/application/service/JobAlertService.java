package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.CreateJobAlertRequest;
import be.smc.education.mystage.api.dto.response.JobAlertResponse;

import java.util.List;

public interface JobAlertService {

    List<JobAlertResponse> getMyAlerts(Long userId);

    JobAlertResponse create(Long userId, CreateJobAlertRequest request);

    void delete(Long userId, Long alertId);

    /** Envoie les alertes arrivées à échéance. Retourne le nombre d'e-mails envoyés. */
    int sendDueAlerts();
}
