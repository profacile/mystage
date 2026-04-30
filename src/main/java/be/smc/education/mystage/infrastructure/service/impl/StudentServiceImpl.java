package be.smc.education.mystage.infrastructure.service.impl;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.api.mapper.StudentMapper;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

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
    public void deleteAccount(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
        studentRepository.delete(student);
    }
}