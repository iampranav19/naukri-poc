package org.pranav.naukri.profile.repository;

import org.pranav.naukri.profile.entity.JobSeekerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, Long> {

    Optional<JobSeekerProfile> findByUserId(Long userId);

    List<JobSeekerProfile> findByUserIdIn(Collection<Long> userIds);
}
