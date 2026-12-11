package org.pranav.naukri.auth.repository;

import org.pranav.naukri.auth.entity.JobPortalUser;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobPortalUserRepository extends JpaRepository<JobPortalUser, Long> {

    Optional<JobPortalUser> findJobPortalUserByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByMobileNumber(String mobileNumber);

    /** Loads each user's company in the same query, for lists that show the company name. */
    @EntityGraph(attributePaths = "company")
    List<JobPortalUser> findByRoleName(String roleName, Sort sort);
}
