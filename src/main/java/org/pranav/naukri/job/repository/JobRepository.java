package org.pranav.naukri.job.repository;

import org.pranav.naukri.job.entity.Job;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyId(Long companyId, Sort sort);

    List<Job> findByStatus(String status, Sort sort);

    List<Job> findByCompanyIdAndStatus(Long companyId, String status, Sort sort);
}
