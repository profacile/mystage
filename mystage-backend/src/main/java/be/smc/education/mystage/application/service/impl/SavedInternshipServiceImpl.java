package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.application.service.SavedInternshipService;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.SavedInternship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.SavedInternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SavedInternshipServiceImpl implements SavedInternshipService {

    private final SavedInternshipRepository savedRepo;
    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional
    public void save(Long userId, Long internshipId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable"));

        if (!savedRepo.existsByStudentIdAndInternshipId(student.getId(), internshipId)) {
            savedRepo.save(SavedInternship.builder()
                    .student(student)
                    .internship(internship)
                    .build());
        }
    }

    @Override
    @Transactional
    public void unsave(Long userId, Long internshipId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));
        savedRepo.deleteByStudentIdAndInternshipId(student.getId(), internshipId);
    }

    @Override
    public boolean isSaved(Long userId, Long internshipId) {
        return studentRepository.findByUserId(userId)
                .map(s -> savedRepo.existsByStudentIdAndInternshipId(s.getId(), internshipId))
                .orElse(false);
    }

    @Override
    public PageResponse<InternshipResponse> getSaved(Long userId, int page, int size) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));

        Page<InternshipResponse> result = savedRepo
                .findByStudentId(student.getId(), PageRequest.of(page, size))
                .map(s -> toResponse(s.getInternship()));

        return PageResponse.from(result);
    }

    private InternshipResponse toResponse(Internship i) {
        return new InternshipResponse(
                i.getId(),
                i.getTitle(),
                i.getDescription(),
                i.getLocation(),
                i.getRemote(),
                i.getStartDate(),
                i.getDurationWeeks(),
                i.getSector(),
                i.getRequiredSkills(),
                i.getCompany().getId(),
                i.getCompany().getName(),
                i.getCompany().getLogoUrl(),
                i.getStatus(),
                i.getInternshipType(),
                i.getPaid(),
                i.getMonthlyCompensation()
        );
    }
}