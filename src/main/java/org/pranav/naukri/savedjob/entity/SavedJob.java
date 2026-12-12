package org.pranav.naukri.savedjob.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.common.entity.BaseEntity;
import org.pranav.naukri.job.entity.Job;

import java.time.Instant;

/** A job a job seeker bookmarked. Deleting the job or the user deletes the bookmark. */
@Entity
@Table(name = "saved_jobs",
        uniqueConstraints = @UniqueConstraint(name = "uk_saved_jobs_job_user", columnNames = {"job_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class SavedJob extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "job_id", nullable = false)
    @ToString.Exclude
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private JobPortalUser user;

    @Column(name = "saved_at", nullable = false)
    private Instant savedAt;

    @PrePersist
    void defaults() {
        if (savedAt == null) {
            savedAt = Instant.now();
        }
    }
}
