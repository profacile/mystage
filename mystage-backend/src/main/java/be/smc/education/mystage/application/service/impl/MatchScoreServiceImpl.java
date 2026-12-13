package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.response.MatchScoreResponse;
import be.smc.education.mystage.application.matching.MatchScoreCalculator;
import be.smc.education.mystage.application.service.MatchScoreService;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MatchScoreServiceImpl implements MatchScoreService {

    static final int MAX_IDS = 50;

    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final MatchScoreCalculator calculator;

    @Override
    public List<MatchScoreResponse> scoresForStudent(Long userId, List<Long> internshipIds) {
        if (internshipIds == null || internshipIds.isEmpty()) return List.of();
        if (internshipIds.size() > MAX_IDS) {
            throw new IllegalArgumentException("Au plus " + MAX_IDS + " offres par requête");
        }
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil étudiant non trouvé"));
        return internshipRepository.findAllById(internshipIds).stream()
                .map(internship -> toResponse(internship.getId(), calculator.score(student, internship)))
                .toList();
    }

    @Override
    public List<MatchScoreResponse> scoresForCompanyInternship(Long userId, Long internshipId) {
        Internship internship = internshipRepository.findById(internshipId)
                .filter(i -> i.getCompany().getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Stage non trouvé avec l'ID: " + internshipId));
        return applicationRepository.findByInternshipId(internshipId, Pageable.unpaged()).stream()
                .map(app -> toResponse(app.getId(), calculator.score(app.getStudent(), internship)))
                .toList();
    }

    private MatchScoreResponse toResponse(Long targetId, MatchScoreCalculator.MatchScore s) {
        return new MatchScoreResponse(targetId, s.score(), s.matchedSkills(), s.missingSkills(), s.profileIncomplete());
    }
}
