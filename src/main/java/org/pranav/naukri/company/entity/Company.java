package org.pranav.naukri.company.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.pranav.naukri.common.entity.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
public class Company extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 500)
    private String logo;

    @Column(nullable = false, length = 100)
    private String industry;

    @Column(nullable = false, length = 50)
    private String size;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating;

    /** Comma-separated list, e.g. "San Francisco,New York,Austin". */
    @Column(length = 1000)
    private String locations;

    @Column(nullable = false)
    private Integer founded;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer employees;

    @Column(length = 500)
    private String website;
}
