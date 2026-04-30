package be.smc.education.mystage.infrastructure.service.impl;

import be.smc.education.mystage.api.dto.request.UpdateCompanyRequest;
import be.smc.education.mystage.api.dto.response.CompanyResponse;
import be.smc.education.mystage.api.mapper.CompanyMapper;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.CompanyRepository;
import be.smc.education.mystage.infrastructure.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;

    @Override
    public CompanyResponse getById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Company non trouvée avec l'ID: " + id));
        return companyMapper.toResponse(company);
    }

    @Override
    public CompanyResponse getMyProfile(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil entreprise non trouvé pour l'utilisateur: " + userId));
        return companyMapper.toResponse(company);
    }

    @Override
    @Transactional
    public CompanyResponse updateProfile(Long userId, UpdateCompanyRequest request) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil entreprise non trouvé pour l'utilisateur: " + userId));

        companyMapper.updateEntityFromRequest(request, company);

        return companyMapper.toResponse(companyRepository.save(company));
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil entreprise non trouvé pour l'utilisateur: " + userId));
        companyRepository.delete(company);
    }
}