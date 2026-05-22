package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.api.dto.response.AuthResponse;
import be.smc.education.mystage.application.service.AuthService;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.infrastructure.persistence.CompanyRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;

import be.smc.education.mystage.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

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
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        String displayName = user.getRole() == Role.STUDENT
                ? studentRepository.findByUserId(user.getId())
                .map(s -> s.getFirstName() + " " + s.getLastName())
                .orElse(user.getEmail())
                : companyRepository.findByUserId(user.getId())
                .map(Company::getName)
                .orElse(user.getEmail());

        return new AuthResponse(
                jwtService.generateToken(user), "Bearer",
                user.getRole().name(),
                displayName  // ✅
        );
    }
}