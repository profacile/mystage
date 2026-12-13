package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.api.mapper.StudentMapper;
import be.smc.education.mystage.domain.entity.School;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.SchoolRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.application.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final SchoolRepository schoolRepository;

    @Override
    public StudentResponse getById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student non trouvé avec l'ID: " + id));
        return studentMapper.toResponse(student);
    }

    @Override
    public StudentResponse getMyProfile(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateProfile(Long userId, UpdateStudentRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));

        studentMapper.updateEntityFromRequest(request, student);

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse joinSchool(Long userId, String joinCode) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
        String code = joinCode == null ? "" : joinCode.trim();
        School school = schoolRepository.findByJoinCodeIgnoreCase(code)
                .orElseThrow(() -> new IllegalArgumentException("Code école invalide"));

        student.setLinkedSchool(school);
        if (student.getSchool() == null || student.getSchool().isBlank()) {
            student.setSchool(school.getName());
        }
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse leaveSchool(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
        student.setLinkedSchool(null);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
        studentRepository.delete(student);
    }
}