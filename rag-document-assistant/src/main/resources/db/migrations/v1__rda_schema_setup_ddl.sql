-- =====================================================
-- Create Database and User
-- =====================================================

CREATE DATABASE rda_schema;
-- LOCAL ACCOUNT DO NOT CREATE IN OTHER ENV
CREATE USER 'rda_user'@'%' IDENTIFIED BY 'P9v@tX3#nLz!Q8wK';

-- ##PROD SETTINGS
-- GRANT SELECT, INSERT, UPDATE, DELETE
-- ON rda_schema.*
-- TO 'rda_user'@'%';

-- ##LOCAL SETTINGS
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, ALTER
ON rda_schema.*
TO 'rda_user'@'%';

-- =====================================================
-- Create Tables
-- =====================================================

CREATE TABLE rda_schema.tenant (
    id CHAR(36) NOT NULL,
    name VARCHAR(255),
    password VARCHAR(255),

    PRIMARY KEY (id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE rda_schema.document (
    id CHAR(36) NOT NULL,
    name VARCHAR(255),
    owner_id CHAR(36) NOT NULL,

    -- Embedded DocumentDetails
    file_size BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
        ON UPDATE CURRENT_TIMESTAMP(),

    -- Embedded EmbeddingDetails
    model VARCHAR(255),
    pipeline_version VARCHAR(255),

    content_hash INT,

    PRIMARY KEY (id),
    CONSTRAINT fk_document_tenant
        FOREIGN KEY (owner_id)
        REFERENCES rda_schema.tenant (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;