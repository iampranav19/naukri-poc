package org.pranav.naukri.contact.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.common.dto.PageResponseDto;
import org.pranav.naukri.contact.dto.ContactResponseDto;
import org.pranav.naukri.contact.entity.Contact;
import org.pranav.naukri.contact.service.ContactService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Contact messages for the admin dashboard. Admin only: see PathsConfig.adminPaths. */
@RestController
@RequestMapping("/admin/contacts")
@RequiredArgsConstructor
public class AdminContactController {

    private final ContactService contactService;

    /**
     * GET /admin/contacts/page?pageNumber=0&pageSize=10&sortBy=createdAt&sortDir=desc&status=OPEN
     * Without status, every message is listed.
     */
    @GetMapping(path = "/page", version = "1.0")
    public ResponseEntity<PageResponseDto<ContactResponseDto>> getContactsPage(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number must be 0 or more") int pageNumber,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must be at most 100") int pageSize,
            @RequestParam(defaultValue = "createdAt")
            @Pattern(regexp = "createdAt|name|email|subject|status",
                    message = "sortBy must be one of: createdAt, name, email, subject, status") String sortBy,
            @RequestParam(defaultValue = "desc")
            @Pattern(regexp = "(?i)asc|desc", message = "sortDir must be asc or desc") String sortDir,
            @RequestParam(required = false)
            @Pattern(regexp = "(?i)OPEN|CLOSED", message = "Status must be OPEN or CLOSED") String status) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        if (!"createdAt".equals(sortBy)) {
            sort = sort.and(Sort.by(Sort.Direction.DESC, "createdAt")); // stable order within equal values
        }
        String normalizedStatus = status == null ? null : status.toUpperCase();
        return ResponseEntity.ok(PageResponseDto.from(
                contactService.getContacts(normalizedStatus, PageRequest.of(pageNumber, pageSize, sort))));
    }

    /** PATCH /admin/contacts/{id}/status: closes the message. */
    @PatchMapping(path = "/{id}/status", version = "1.0")
    public ResponseEntity<ContactResponseDto> closeContact(
            @PathVariable @Positive(message = "Contact id must be a positive number") Long id) {
        return ResponseEntity.ok(contactService.updateStatus(id, Contact.STATUS_CLOSED));
    }
}
