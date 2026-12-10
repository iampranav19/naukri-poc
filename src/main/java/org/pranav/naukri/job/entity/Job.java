package org.pranav.naukri.job.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.pranav.naukri.common.entity.BaseEntity;
import org.pranav.naukri.company.entity.Company;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Job extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 255)
    @NotNull
    @Column(name = "title", nullable = false)
    private String title;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "company_id", nullable = false)
    @ToString.Exclude
    private Company company;

    @Size(max = 255)
    @NotNull
    @Column(name = "location", nullable = false)
    private String location;

    /** On-site, Remote, Hybrid */
    @Size(max = 50)
    @NotNull
    @Column(name = "work_type", nullable = false, length = 50)
    private String workType;

    /** Full-time, Part-time, Contract, Freelance */
    @Size(max = 50)
    @NotNull
    @Column(name = "job_type", nullable = false, length = 50)
    private String jobType;

    @Size(max = 100)
    @NotNull
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    /** Entry Level, Mid Level, Senior Level, Executive Level */
    @Size(max = 50)
    @NotNull
    @Column(name = "experience_level", nullable = false, length = 50)
    private String experienceLevel;

    @NotNull
    @Column(name = "salary_min", nullable = false, precision = 12, scale = 2)
    private BigDecimal salaryMin;

    @NotNull
    @Column(name = "salary_max", nullable = false, precision = 12, scale = 2)
    private BigDecimal salaryMax;

    @Size(max = 10)
    @NotNull
    @ColumnDefault("'USD'")
    @Column(name = "salary_currency", nullable = false, length = 10)
    private String salaryCurrency;

    @Size(max = 20)
    @NotNull
    @ColumnDefault("'year'")
    @Column(name = "salary_period", nullable = false, length = 20)
    private String salaryPeriod;

    @NotNull
    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    /** JSON array stored as text, e.g. ["Java", "Spring"]. */
    @Lob
    @Column(name = "requirements")
    private String requirements;

    /** JSON array stored as text, e.g. ["401(k)", "Remote Work"]. */
    @Lob
    @Column(name = "benefits")
    private String benefits;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "posted_date", nullable = false)
    private Instant postedDate;

    @Column(name = "application_deadline")
    private Instant applicationDeadline;

    @ColumnDefault("0")
    @Column(name = "applications_count")
    private Integer applicationsCount;

    @ColumnDefault("false")
    @Column(name = "featured")
    private Boolean featured;

    @ColumnDefault("false")
    @Column(name = "urgent")
    private Boolean urgent;

    @ColumnDefault("false")
    @Column(name = "remote")
    private Boolean remote;

    /** ACTIVE, CLOSED, DRAFT */
    @Size(max = 20)
    @NotNull
    @ColumnDefault("'ACTIVE'")
    @Column(name = "status", nullable = false, length = 20)
    private String status;
}
