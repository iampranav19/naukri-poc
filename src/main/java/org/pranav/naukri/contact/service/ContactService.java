package org.pranav.naukri.contact.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.contact.dto.ContactRequestDto;
import org.pranav.naukri.contact.dto.ContactResponseDto;
import org.pranav.naukri.contact.entity.Contact;
import org.pranav.naukri.contact.exception.ContactNotFoundException;
import org.pranav.naukri.contact.repository.ContactRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactService {

    private final ContactRepository contactRepository;

    @Transactional
    public ContactResponseDto saveContact(ContactRequestDto request) {
        Contact saved = contactRepository.save(request.toEntity());
        return ContactResponseDto.from(saved);
    }

    /** All messages, or only those with the given status when it is not null. */
    public Page<ContactResponseDto> getContacts(String status, Pageable pageable) {
        Page<Contact> contacts = status == null
                ? contactRepository.findAll(pageable)
                : contactRepository.findByStatus(status, pageable);
        return contacts.map(ContactResponseDto::from);
    }

    public ContactResponseDto getContactById(Long id) {
        return contactRepository.findById(id)
                .map(ContactResponseDto::from)
                .orElseThrow(() -> new ContactNotFoundException(id));
    }

    @Transactional
    public ContactResponseDto updateStatus(Long id, String status) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException(id));
        contact.setStatus(status);
        return ContactResponseDto.from(contact);
    }
}
