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
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by  VARCHAR(20)  NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT NULL,
    updated_by  VARCHAR(20) DEFAULT NULL
    );

-- Create contacts table
CREATE TABLE IF NOT EXISTS contacts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    user_type   VARCHAR(50)  NOT NULL,
    subject     VARCHAR(255) NOT NULL,
    message     CLOB         NOT NULL,
    status      VARCHAR(20)  DEFAULT 'NEW' NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by  VARCHAR(20)  NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT NULL,
    updated_by  VARCHAR(20)  DEFAULT NULL
);
