package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.api.mapper.StudentMapper;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.application.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock StudentRepository studentRepository;
    @Mock StudentMapper studentMapper;
    @Mock be.smc.education.mystage.infrastructure.persistence.SchoolRepository schoolRepository;
    @InjectMocks StudentServiceImpl studentService;

    @Test
    @DisplayName("getById : retourne response si étudiant trouvé")
    void getById_existingStudent_returnsResponse() {
        Student student = buildStudent(1L, "alice@example.com");
        StudentResponse response = new StudentResponse(1L, "alice@example.com", "Alice", "Test",
                null, null, null, null, null, null, null, null);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentMapper.toResponse(student)).thenReturn(response);

        StudentResponse result = studentService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("getById : lance exception si non trouvé")
    void getById_notFound_throwsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getMyProfile : retourne profil de l'utilisateur connecté")
    void getMyProfile_existingUser_returnsResponse() {
        Student student = buildStudent(1L, "alice@example.com");
        StudentResponse response = new StudentResponse(1L, "alice@example.com", "Alice", "Test",
                null, null, null, null, null, null, null, null);

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(studentMapper.toResponse(student)).thenReturn(response);

        StudentResponse result = studentService.getMyProfile(1L);

        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("updateProfile : met à jour et retourne le profil")
    void updateProfile_validRequest_returnsUpdated() {
        Student student = buildStudent(1L, "alice@example.com");
        StudentResponse response = new StudentResponse(1L, "alice@example.com", "Alice", "Updated",
                null, null, null, null, null, null, null, null);
        UpdateStudentRequest request = new UpdateStudentRequest(
                "Alice", "Updated", null, null, null, null, null, null
        );

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toResponse(student)).thenReturn(response);

        StudentResponse result = studentService.updateProfile(1L, request);

        assertThat(result).isNotNull();
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("deleteAccount : supprime le profil étudiant")
    void deleteAccount_existingUser_deletesStudent() {
        Student student = buildStudent(1L, "alice@example.com");

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));

        studentService.deleteAccount(1L);

        verify(studentRepository).delete(student);
    }

    @Test
    @DisplayName("deleteAccount : lance exception si non trouvé")
    void deleteAccount_notFound_throwsException() {
        when(studentRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteAccount(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Student buildStudent(Long id, String email) {
        User user = User.builder()
                .email(email)
                .password("hash")
                .role(Role.STUDENT)
                .build();
        user.setId(1L);

        Student student = Student.builder()
                .user(user)
                .firstName("Alice")
                .lastName("Test")
                .build();
        student.setId(id);

        return student;
    }
}