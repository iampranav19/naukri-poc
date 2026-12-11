package org.pranav.naukri.company.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.pranav.naukri.company.entity.Company;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Body for creating or updating a company. Size limits match the columns in jobportal-schema.sql.
 * locations may be a comma-separated string ("Pune, Austin") or an array (["Pune", "Austin"]).
 */
public record CompanyRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most 255 characters")
        String name,

        @Size(max = 500, message = "Logo must be at most 500 characters")
        String logo,

        @NotBlank(message = "Industry is required")
        @Size(max = 100, message = "Industry must be at most 100 characters")
        String industry,

        @NotBlank(message = "Size is required")
        @Size(max = 50, message = "Size must be at most 50 characters")
        String size,

        @NotNull(message = "Rating is required")
        @DecimalMin(value = "0", message = "Rating must be between 0 and 5")
        @DecimalMax(value = "5", message = "Rating must be between 0 and 5")
        @Digits(integer = 1, fraction = 2, message = "Rating can have at most 2 decimals")
        BigDecimal rating,

        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> locations,

        @NotNull(message = "Founded year is required")
        @Min(value = 1800, message = "Founded year must be 1800 or later")
        @Max(value = 2100, message = "Founded year must be 2100 or earlier")
        Integer founded,

        @Size(max = 10000, message = "Description must be at most 10000 characters")
        String description,

        @Min(value = 0, message = "Employees can not be negative")
        Integer employees,

        @Size(max = 500, message = "Website must be at most 500 characters")
        String website
) {

    public Company toEntity() {
        Company company = new Company();
        applyTo(company);
        return company;
    }

    /** Copies every client-editable field; blank optional fields are stored as null. */
    public void applyTo(Company company) {
        company.setName(name.trim());
        company.setLogo(blankToNull(logo));
        company.setIndustry(industry.trim());
        company.setSize(size.trim());
        company.setRating(rating);
        company.setLocations(joinLocations());
        company.setFounded(founded);
        company.setDescription(blankToNull(description));
        company.setEmployees(employees);
        company.setWebsite(blankToNull(website));
    }

    /** Stored as one comma-separated column; each entry may itself hold commas. */
    private String joinLocations() {
        if (locations == null) {
            return null;
        }
        String joined = locations.stream()
                .filter(Objects::nonNull)
                .flatMap(entry -> Arrays.stream(entry.split(",")))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(","));
        return joined.isEmpty() ? null : joined;
    }

    /** Location column is 1000 chars; checked here because the limit applies to the joined value. */
    @AssertTrue(message = "Locations must be at most 1000 characters in total")
    public boolean isLocationsLengthValid() {
        String joined = joinLocations();
        return joined == null || joined.length() <= 1000;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
