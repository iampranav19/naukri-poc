package org.pranav.naukri.company;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.company.dto.CompanyDto;
import org.pranav.naukri.company.service.CompanyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping(version = "1.0")
    public ResponseEntity<List<CompanyDto>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @GetMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<CompanyDto> getCompanyById(@PathVariable @Positive(message = "Company id must be a positive number") Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }
}
