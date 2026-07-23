package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.ApplyRequest;
import be.smc.education.mystage.api.dto.request.UpdateApplicationAdminRequest;
import be.smc.education.mystage.api.dto.request.UpdateConventionRequest;
import be.smc.education.mystage.api.dto.response.ApplicationResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.domain.enums.ApplicationStatus;

public interface ApplicationService {

    ApplicationResponse apply(Long userId, Long internshipId, ApplyRequest request);

    PageResponse<ApplicationResponse> getMyApplications(Long userId, int page, int size);

    PageResponse<ApplicationResponse> getApplicationsForInternship(Long userId, Long internshipId, int page, int size);

    ApplicationResponse getById(Long userId, Long applicationId);

    PageResponse<ApplicationResponse> getAdminMatches(int page, int size);

    ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus);

    ApplicationResponse confirmByStudent(Long userId, Long applicationId);

    ApplicationResponse declineByStudent(Long userId, Long applicationId);

    ApplicationResponse updateAdminFollowUp(Long applicationId, UpdateApplicationAdminRequest request);

    ApplicationResponse uploadStudentConvention(Long userId, Long applicationId, UpdateConventionRequest request);

    ApplicationResponse uploadCompanyConvention(Long userId, Long applicationId, UpdateConventionRequest request);

    void withdraw(Long userId, Long applicationId);
}
