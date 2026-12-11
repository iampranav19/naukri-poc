package org.pranav.naukri.company;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.company.dto.CompanyDto;
import org.pranav.naukri.company.dto.CompanyRequestDto;
import org.pranav.naukri.company.service.CompanyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Reading is public; creating, updating and deleting are admin only (see PathsConfig.adminWritePaths). */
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

    @PostMapping(version = "1.0")
    public ResponseEntity<CompanyDto> createCompany(@Valid @RequestBody CompanyRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(request));
    }

    @PutMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<CompanyDto> updateCompany(
            @PathVariable @Positive(message = "Company id must be a positive number") Long id,
            @Valid @RequestBody CompanyRequestDto request) {
        return ResponseEntity.ok(companyService.updateCompany(id, request));
    }

    @DeleteMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<Void> deleteCompany(
            @PathVariable @Positive(message = "Company id must be a positive number") Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}
