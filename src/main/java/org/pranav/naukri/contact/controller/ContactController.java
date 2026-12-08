package org.pranav.naukri.contact.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.contact.dto.ContactRequestDto;
import org.pranav.naukri.contact.dto.ContactResponseDto;
import org.pranav.naukri.contact.service.ContactService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping(version = "1.0")
    public ResponseEntity<String> saveContactMsg(@Valid @RequestBody ContactRequestDto contactRequestDto) {
        contactService.saveContact(contactRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Request processed successfully");
    }

    @GetMapping(version = "1.0")
    public ResponseEntity<List<ContactResponseDto>> fetchContactsByStatus(
            @RequestParam
            @NotBlank(message = "Status can not be blank")
            @Size(min = 3, message = "Status length should be of minimum 3 chars") String status) {
        return ResponseEntity.ok(contactService.getContactsByStatus(status.trim().toUpperCase()));
    }

}
