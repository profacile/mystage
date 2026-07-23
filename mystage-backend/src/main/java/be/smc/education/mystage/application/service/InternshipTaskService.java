package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.CreateInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.ReviewInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.SubmitInternshipTaskRequest;
import be.smc.education.mystage.api.dto.response.InternshipTaskResponse;

import java.util.List;

public interface InternshipTaskService {

    List<InternshipTaskResponse> getTasks(Long userId, Long applicationId);

    InternshipTaskResponse createTask(Long userId, Long applicationId, CreateInternshipTaskRequest request);

    InternshipTaskResponse submitTask(Long userId, Long taskId, SubmitInternshipTaskRequest request);

    InternshipTaskResponse reviewTask(Long userId, Long taskId, ReviewInternshipTaskRequest request);

    void deleteTask(Long userId, Long taskId);
}
