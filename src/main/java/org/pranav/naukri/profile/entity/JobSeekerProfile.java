package org.pranav.naukri.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.common.entity.BaseEntity;

/** A job seeker's profile, with the picture and resume stored as bytes. Deleted with its user. */
@Entity
@Table(name = "job_seeker_profiles")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class JobSeekerProfile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @ToString.Exclude
    private JobPortalUser user;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "experience_level", length = 50)
    private String experienceLevel;

    @Lob
    @Column(name = "professional_bio")
    private String professionalBio;

    @Column(name = "portfolio_website", length = 500)
    private String portfolioWebsite;

    @Lob
    @Column(name = "profile_picture")
    @ToString.Exclude
    private byte[] profilePicture;

    @Column(name = "profile_picture_name")
    private String profilePictureName;

    @Column(name = "profile_picture_type", length = 100)
    private String profilePictureType;

    @Lob
    @Column(name = "resume")
    @ToString.Exclude
    private byte[] resume;

    @Column(name = "resume_name")
    private String resumeName;

    @Column(name = "resume_type", length = 100)
    private String resumeType;

    /** Everything the UI needs before it lets a job seeker apply: all text fields, a picture and a resume. */
    public boolean isComplete() {
        return notBlank(jobTitle) && notBlank(location) && notBlank(experienceLevel) && notBlank(professionalBio)
                && profilePicture != null && resume != null;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
