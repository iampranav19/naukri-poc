package org.pranav.naukri.common.config;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.pranav.naukri.auth.entity.Role;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Loads seed data on startup. The H2 database is file-based, so each script runs only while its
 * table is empty: running it again would hit the unique constraint on companies.name (and duplicate jobs).
 * Companies and jobs are checked separately, so a database seeded before the jobs data existed still gets it.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String COMPANIES_SCRIPT = "sql/jobportal-companies-data.sql";
    /** Jobs refer to companies by id 1..30, in the order the companies script inserts them. */
    private static final String JOBS_SCRIPT = "sql/jobportal-jobs-data.sql";
    private static final List<String> ROLES = List.of(Role.JOB_SEEKER, Role.EMPLOYER, Role.ADMIN);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DataSeeder(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void run(ApplicationArguments args) {
        seedRoles();
        seedIfEmpty("companies", COMPANIES_SCRIPT);
        seedIfEmpty("jobs", JOBS_SCRIPT);
    }

    /** Runs every startup: adds any role that is missing, leaves existing ones untouched. */
    private void seedRoles() {
        for (String role : ROLES) {
            int added = jdbcTemplate.update(
                    "INSERT INTO roles (name, created_by) SELECT ?, 'SYSTEM' "
                            + "WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = ?)", role, role);
            if (added > 0) {
                log.info("Seeded role {}", role);
            }
        }
    }

    /** {@code table} is one of our own constants, never user input. */
    private void seedIfEmpty(String table, String script) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        if (count != null && count > 0) {
            log.info("Table {} already has {} rows; skipping {}", table, count, script);
            return;
        }
        log.info("Table {} is empty; loading {}", table, script);
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(script));
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
    }
}
