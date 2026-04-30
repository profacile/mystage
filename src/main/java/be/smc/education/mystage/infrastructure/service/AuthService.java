package be.smc.education.mystage.infrastructure.service;


import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.api.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse registerCompany(RegisterCompanyRequest request);
    AuthResponse registerStudent(RegisterStudentRequest request);
    AuthResponse login(LoginRequest request);
}