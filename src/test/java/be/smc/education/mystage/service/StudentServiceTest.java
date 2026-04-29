package be.smc.education.mystage.service;

import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    StudentRepository studentRepository;
    @InjectMocks StudentServiceImpl studentService;

    @Test
    @DisplayName("getById : étudiant existant → retourne StudentResponse")
    void getById_existingStudent_returnsResponse() {
        // TODO: given → Student mockée, when → studentRepository.findById retourne la mock
        //       then → assertThat(result).isNotNull()
        //              assertThat(result.firstName()).isEqualTo(...)
    }

    @Test
    @DisplayName("getById : étudiant inexistant → lève EntityNotFoundException")
    void getById_notFound_throwsException() {
        // TODO: given → studentRepository.findById retourne Optional.empty()
        //       then → assertThatThrownBy(() -> studentService.getById(99L))
        //              .isInstanceOf(EntityNotFoundException.class)
    }

    @Test
    @DisplayName("updateProfile : champs partiels → seuls les champs fournis sont mis à jour")
    void updateProfile_partialUpdate_onlyUpdateProvidedFields() {
        // TODO
    }

    // ─── Helpers ────────────────────────────

    private Student buildStudent(Long id, String email) {
        User user = User.builder().id(1L).email(email).role(Role.ETUDIANT).build();
        return Student.builder().id(id).user(user).firstName("Alice").lastName("Test").build();
    }
}