package org.pranav.naukri.contact.dto;

import org.pranav.naukri.contact.entity.Contact;

import java.time.Instant;

public record ContactResponseDto(
        Long id,
        String name,
        String email,
        String userType,
        String subject,
        String message,
        String status,
        Instant createdAt
) {

    public static ContactResponseDto from(Contact contact) {
        return new ContactResponseDto(
                contact.getId(),
                contact.getName(),
                contact.getEmail(),
                contact.getUserType(),
                contact.getSubject(),
                contact.getMessage(),
                contact.getStatus(),
                contact.getCreatedAt()
        );
    }
}
