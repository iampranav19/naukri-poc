package org.pranav.naukri.savedjob.repository;

import org.pranav.naukri.savedjob.entity.SavedJob;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    /** A seeker's saved jobs with each job's company, for the Saved Jobs page. */
    @EntityGraph(attributePaths = {"job", "job.company"})
    List<SavedJob> findByUserIdOrderBySavedAtDesc(Long userId);

    Optional<SavedJob> findByJobIdAndUserId(Long jobId, Long userId);

    boolean existsByJobIdAndUserId(Long jobId, Long userId);

    @Query("select s.job.id from SavedJob s where s.user.id = :userId order by s.savedAt desc")
    List<Long> findJobIdsByUserId(@Param("userId") Long userId);
}
