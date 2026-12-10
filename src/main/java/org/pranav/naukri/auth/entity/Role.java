package org.pranav.naukri.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.pranav.naukri.common.entity.BaseEntity;

/**
 * A user's role. The name is used as-is as the Spring Security authority, so it keeps the ROLE_ prefix
 * (hasRole("ADMIN") matches ROLE_ADMIN).
 *
 * There is no @OneToMany back to users: nothing needs "all users with a role", and the
 * bi-directional mapping would only add weight.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Role extends BaseEntity {

    public static final String JOB_SEEKER = "ROLE_JOB_SEEKER";
    public static final String EMPLOYER = "ROLE_EMPLOYER";
    public static final String ADMIN = "ROLE_ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Size(max = 50)
    @NotNull
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;
}
