package org.pranav.naukri.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.pranav.naukri.contact.entity.Contact;

/**
 * Incoming contact-form submission. Status and audit fields are set by the server.
 * Size limits match the column sizes in jobportal-schema.sql.
 */
public record ContactRequestDto(

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @NotBlank(message = "User type is required")
        @Size(max = 50, message = "User type must be at most 50 characters")
        String userType,

        @NotBlank(message = "Subject is required")
        @Size(min = 3, max = 255, message = "Subject must be between 3 and 255 characters")
        String subject,

        @NotBlank(message = "Message is required")
        @Size(min = 5, max = 5000, message = "Message must be between 5 and 5000 characters")
        String message
) {

    public Contact toEntity() {
        Contact contact = new Contact();
        contact.setName(name.trim());
        contact.setEmail(email.trim());
        contact.setUserType(userType.trim());
        contact.setSubject(subject.trim());
        contact.setMessage(message.trim());
        return contact;
    }
}
