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

CREATE TABLE rda_schema.document (
    id VARCHAR(255) NOT NULL,
    name VARCHAR(255),
    owner_id VARCHAR(255),

    -- Embedded DocumentDetails
    file_size BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP()
        ON UPDATE CURRENT_TIMESTAMP(),

    -- Embedded EmbeddingDetails
    model VARCHAR(255),
    pipeline_version VARCHAR(255),

    content_hash INT,

    PRIMARY KEY (id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;