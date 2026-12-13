package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterAdminRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.api.dto.response.AuthResponse;
import be.smc.education.mystage.application.service.AuthService;
import be.smc.education.mystage.api.dto.request.RegisterSchoolRequest;
import be.smc.education.mystage.application.service.SchoolService;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.domain.entity.School;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.CompanyRepository;
import be.smc.education.mystage.infrastructure.persistence.SchoolRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;

import be.smc.education.mystage.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final SchoolRepository schoolRepository;
    private final SchoolService schoolService;

    @Value("${app.admin.registration-token:}")
    private String adminRegistrationToken;

    @Override
    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }

        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .build());

        studentRepository.save(Student.builder()
                .user(user)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build());

        return new AuthResponse(
                jwtService.generateToken(user), "Bearer",
                user.getRole().name(),
                request.firstName() + " " + request.lastName()
        );
    }

    @Override
    @Transactional
    public AuthResponse registerCompany(RegisterCompanyRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }

        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.COMPANY)
                .build());

        companyRepository.save(Company.builder()
                .user(user)
                .name(request.name())
                .sector(request.sector())
                .size(request.size())
                .website(request.website())
                .build());

        return new AuthResponse(
                jwtService.generateToken(user), "Bearer",
                user.getRole().name(),
                request.name()
        );
    }

    @Override
    @Transactional
    public AuthResponse registerSchool(RegisterSchoolRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }

        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.SCHOOL)
                .build());

        schoolRepository.save(School.builder()
                .user(user)
                .name(request.name().trim())
                .city(blankToNull(request.city()))
                .contactName(blankToNull(request.contactName()))
                .phone(blankToNull(request.phone()))
                .website(blankToNull(request.website()))
                .joinCode(schoolService.generateUniqueJoinCode())
                .build());

        return new AuthResponse(
                jwtService.generateToken(user), "Bearer",
                user.getRole().name(),
                request.name().trim()
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    @Transactional
    public AuthResponse registerAdmin(RegisterAdminRequest request) {
        if (adminRegistrationToken == null || adminRegistrationToken.isBlank()) {
            throw new IllegalStateException("L'inscription administrateur n'est pas activee");
        }

        if (!adminRegistrationToken.equals(request.setupToken())) {
            throw new IllegalArgumentException("Token administrateur invalide");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email deja utilise");
        }

        User user = userRepository.save(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ADMIN)
                .build());

        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                user.getRole().name(),
                request.name()
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        String displayName = switch (user.getRole()) {
            case STUDENT -> studentRepository.findByUserId(user.getId())
                    .map(s -> s.getFirstName() + " " + s.getLastName())
                    .orElse(user.getEmail());
            case COMPANY -> companyRepository.findByUserId(user.getId())
                    .map(Company::getName)
                    .orElse(user.getEmail());
            case SCHOOL -> schoolRepository.findByUserId(user.getId())
                    .map(School::getName)
                    .orElse(user.getEmail());
            case ADMIN -> user.getEmail();
        };

        return new AuthResponse(
                jwtService.generateToken(user), "Bearer",
                user.getRole().name(),
                displayName  // ✅
        );
    }

    @Transactional
    @Override
    public void forgotPassword(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            userRepository.save(user);
            emailService.sendPasswordReset(email, token);
        });
        // Toujours répondre OK — ne pas révéler si l'email existe
    }

    @Transactional
    @Override
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token invalide"));

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expiré");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }
}
