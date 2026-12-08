package org.pranav.naukri.company.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.company.dto.CompanyDto;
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
}
