package be.smc.education.mystage.application.service;


import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterAdminRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.api.dto.response.AuthResponse;
import org.springframework.transaction.annotation.Transactional;

public interface AuthService {
    AuthResponse registerCompany(RegisterCompanyRequest request);
    AuthResponse registerStudent(RegisterStudentRequest request);
    AuthResponse registerAdmin(RegisterAdminRequest request);
    AuthResponse registerSchool(be.smc.education.mystage.api.dto.request.RegisterSchoolRequest request);
    AuthResponse login(LoginRequest request);
    void forgotPassword(String email);
    void resetPassword(String token, String newPassword);
}
