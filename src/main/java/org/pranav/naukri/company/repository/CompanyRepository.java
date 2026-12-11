package org.pranav.naukri.company.repository;

import org.pranav.naukri.company.entity.Company;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByName(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /** Loads jobs in the same query so CompanyDto mapping does not trigger N+1 selects. */
    @Override
    @EntityGraph(attributePaths = "jobs")
    List<Company> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "jobs")
    Optional<Company> findById(Long id);
}
