package org.pranav.naukri.company.dto;

import org.pranav.naukri.company.entity.Company;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public record CompanyDto(
        Long id,
        String name,
        String logo,
        String industry,
        String size,
        BigDecimal rating,
        List<String> locations,
        Integer founded,
        String description,
        Integer employees,
        String website
) {

    public static CompanyDto from(Company company) {
        return new CompanyDto(
                company.getId(),
                company.getName(),
                company.getLogo(),
                company.getIndustry(),
                company.getSize(),
                company.getRating(),
                splitLocations(company.getLocations()),
                company.getFounded(),
                company.getDescription(),
                company.getEmployees(),
                company.getWebsite()
        );
    }

    private static List<String> splitLocations(String locations) {
        if (locations == null || locations.isBlank()) {
            return List.of();
        }
        return Arrays.stream(locations.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
