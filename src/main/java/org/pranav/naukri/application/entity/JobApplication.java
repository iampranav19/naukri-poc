package org.pranav.naukri.application.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.common.entity.BaseEntity;
import org.pranav.naukri.job.entity.Job;

import java.time.Instant;
import java.util.List;

/** A job seeker's application to one job. Deleting the job or the user deletes the application. */
@Entity
@Table(name = "job_applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_applications_job_user", columnNames = {"job_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class JobApplication extends BaseEntity {

    /** The values the employer's Applicants page shows and sends back, in pipeline order. */
    public static final List<String> STATUSES = List.of("Applied", "In Review", "Interview", "Hired", "Rejected");
    public static final String STATUS_APPLIED = "Applied";
    /** Final decisions: once made, the job seeker can no longer withdraw. */
    public static final List<String> FINAL_STATUSES = List.of("Hired", "Rejected");

    public boolean isDecided() {
        return status != null && FINAL_STATUSES.stream().anyMatch(status::equalsIgnoreCase);
    }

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

    @Lob
    @Column(name = "cover_letter")
    private String coverLetter;

    @ColumnDefault("'Applied'")
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /** Employer's private notes; never shown to the applicant. */
    @Lob
    @Column(name = "notes")
    private String notes;

    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt;

    @PrePersist
    void defaults() {
        if (status == null) {
            status = STATUS_APPLIED;
        }
        if (appliedAt == null) {
            appliedAt = Instant.now();
        }
    }
}
