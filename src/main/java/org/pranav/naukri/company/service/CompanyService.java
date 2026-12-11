package org.pranav.naukri.company.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.company.dto.CompanyDto;
import org.pranav.naukri.company.dto.CompanyRequestDto;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.company.exception.CompanyNotFoundException;
import org.pranav.naukri.company.repository.CompanyRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<CompanyDto> getAllCompanies() {
        return companyRepository.findAll(Sort.by("name")).stream()
                .map(CompanyDto::from)
                .toList();
    }

    public CompanyDto getCompanyById(Long id) {
        return companyRepository.findById(id)
                .map(CompanyDto::from)
                .orElseThrow(() -> new CompanyNotFoundException(id));
    }

    @Transactional
    public CompanyDto createCompany(CompanyRequestDto request) {
        if (companyRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw duplicateName(request.name());
        }
        return CompanyDto.from(companyRepository.save(request.toEntity()));
    }

    @Transactional
    public CompanyDto updateCompany(Long id, CompanyRequestDto request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw duplicateName(request.name());
        }
        request.applyTo(company);
        return CompanyDto.from(company);
    }

    /** Deletes the company with its jobs; employers assigned to it are left without a company. */
    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        companyRepository.delete(company);
    }

    private static ConflictException duplicateName(String name) {
        return new ConflictException("A company named '" + name.trim() + "' already exists");
    }
}
