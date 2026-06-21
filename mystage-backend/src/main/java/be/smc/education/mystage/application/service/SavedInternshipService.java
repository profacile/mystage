package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;

public interface SavedInternshipService {
    void save(Long userId, Long internshipId);
    void unsave(Long userId, Long internshipId);
    boolean isSaved(Long userId, Long internshipId);
    PageResponse<InternshipResponse> getSaved(Long userId, int page, int size);
}