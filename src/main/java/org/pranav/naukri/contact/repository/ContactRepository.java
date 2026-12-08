package org.pranav.naukri.contact.repository;

import org.pranav.naukri.contact.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findByStatusOrderByCreatedAtDesc(String status);
}
