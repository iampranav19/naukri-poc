-- Create companies table
CREATE TABLE IF NOT EXISTS companies (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         name VARCHAR(255) NOT NULL UNIQUE,
    logo VARCHAR(500),
    industry VARCHAR(100) NOT NULL,
    size VARCHAR(50) NOT NULL,
    rating DECIMAL(3,2) NOT NULL,
    locations VARCHAR(1000),
    founded INT NOT NULL,
    description TEXT,
    employees INT,
    website VARCHAR(500),
    created_at  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by  VARCHAR(20)  NOT NULL,
    updated_at  TIMESTAMP   DEFAULT NULL,
    updated_by  VARCHAR(20) DEFAULT NULL
    );

-- Create contacts table
CREATE TABLE IF NOT EXISTS contacts (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    user_type VARCHAR(50) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'OPEN' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP DEFAULT NULL,
    updated_by VARCHAR(20) DEFAULT NULL
    );

-- Create jobs table
CREATE TABLE IF NOT EXISTS jobs (
                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    title VARCHAR(255) NOT NULL,
    company_id BIGINT NOT NULL,
    location VARCHAR(255) NOT NULL,
    work_type VARCHAR(50) NOT NULL, -- On-site, Remote, Hybrid
    job_type VARCHAR(50) NOT NULL, -- Full-time, Part-time, Contract, Freelance
    category VARCHAR(100) NOT NULL, -- Technology, Design, Marketing, Sales, Finance, Healthcare, Education, Operations
    experience_level VARCHAR(50) NOT NULL, -- Entry Level, Mid Level, Senior Level, Executive Level
    salary_min DECIMAL(12,2) NOT NULL,
    salary_max DECIMAL(12,2) NOT NULL,
    salary_currency VARCHAR(10) DEFAULT 'USD' NOT NULL,
    salary_period VARCHAR(20) DEFAULT 'year' NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT, -- JSON array stored as text
    benefits TEXT, -- JSON array stored as text
    posted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    application_deadline TIMESTAMP,
    applications_count INT DEFAULT 0,
    featured BOOLEAN DEFAULT FALSE,
    urgent BOOLEAN DEFAULT FALSE,
    remote BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'ACTIVE' NOT NULL, -- ACTIVE, CLOSED, DRAFT
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP DEFAULT NULL,
    updated_by VARCHAR(20) DEFAULT NULL,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
    );

-- Create roles table
CREATE TABLE IF NOT EXISTS roles (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP   DEFAULT NULL,
    updated_by VARCHAR(20) DEFAULT NULL
);

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(500) NOT NULL,
    mobile_number VARCHAR(20) UNIQUE,
    role_id       BIGINT NOT NULL,
    company_id    BIGINT NULL,
    created_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by    VARCHAR(20) NOT NULL,
    updated_at    TIMESTAMP   DEFAULT NULL,
    updated_by    VARCHAR(20) DEFAULT NULL,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT fk_users_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE SET NULL
);

-- Create job_applications table: one application per user per job
CREATE TABLE IF NOT EXISTS job_applications (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id       BIGINT NOT NULL,
    user_id      BIGINT NOT NULL,
    cover_letter TEXT,
    status       VARCHAR(20) DEFAULT 'Applied' NOT NULL, -- Applied, In Review, Interview, Hired, Rejected
    notes        TEXT,                                   -- employer's private notes
    applied_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by   VARCHAR(20) NOT NULL,
    updated_at   TIMESTAMP   DEFAULT NULL,
    updated_by   VARCHAR(20) DEFAULT NULL,
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_applications_job_user UNIQUE (job_id, user_id)
);

-- Create saved_jobs table: a job seeker's bookmarks, one per user per job
CREATE TABLE IF NOT EXISTS saved_jobs (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id     BIGINT NOT NULL,
    user_id    BIGINT NOT NULL,
    saved_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(20) NOT NULL,
    updated_at TIMESTAMP   DEFAULT NULL,
    updated_by VARCHAR(20) DEFAULT NULL,
    CONSTRAINT fk_saved_jobs_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_jobs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_saved_jobs_job_user UNIQUE (job_id, user_id)
);

-- Create job_seeker_profiles table: at most one profile per user, files stored in the row
CREATE TABLE IF NOT EXISTS job_seeker_profiles (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id              BIGINT       NOT NULL UNIQUE,
    job_title            VARCHAR(100),
    location             VARCHAR(100),
    experience_level     VARCHAR(50),  -- Entry Level, Mid Level, Senior Level, Lead Level
    professional_bio     TEXT,
    portfolio_website    VARCHAR(500),
    profile_picture      BLOB,
    profile_picture_name VARCHAR(255),
    profile_picture_type VARCHAR(100),
    resume               BLOB,
    resume_name          VARCHAR(255),
    resume_type          VARCHAR(100),
    created_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by           VARCHAR(20)  NOT NULL,
    updated_at           TIMESTAMP    DEFAULT NULL,
    updated_by           VARCHAR(20)  DEFAULT NULL,
    CONSTRAINT fk_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
