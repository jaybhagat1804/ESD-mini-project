-- =====================================================================
-- Academic ERP - Slice 8.4 Placement Add Offer
-- create_tables.sql : database + tables (PKs, UNIQUE, CHECK, NOT NULL)
-- Foreign keys are added separately in alter_tables.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE academic_erp;

-- ---------------------------------------------------------------------
-- departments : university departments (Admin, Accounts, Outreach ...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS departments (
    department_id   INT             NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100)    NOT NULL,
    capacity        INT             NOT NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id),
    CONSTRAINT uk_departments_name UNIQUE (name),
    CONSTRAINT ck_departments_capacity CHECK (capacity > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- employees : login identity (Google email) + department for RBAC
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employees (
    employee_id     INT             NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)     NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100)    NOT NULL,
    title           VARCHAR(50),
    photograph_path VARCHAR(255),
    department_id   INT             NOT NULL,
    CONSTRAINT pk_employees PRIMARY KEY (employee_id),
    CONSTRAINT uk_employees_email UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- domains : academic programmes (M.Tech CSE, iMTech ECE ...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS domains (
    domain_id       INT             NOT NULL AUTO_INCREMENT,
    program         VARCHAR(100)    NOT NULL,
    batch           INT             NOT NULL,
    capacity        INT             NOT NULL,
    qualification   VARCHAR(255),
    CONSTRAINT pk_domains PRIMARY KEY (domain_id),
    CONSTRAINT uk_domains_program_batch UNIQUE (program, batch),
    CONSTRAINT ck_domains_capacity CHECK (capacity > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- specialisation : course specialisations (Theory & Systems, Data Science ...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS specialisation (
    specialisation_id   INT             NOT NULL AUTO_INCREMENT,
    code                VARCHAR(20)     NOT NULL,
    name                VARCHAR(100)    NOT NULL,
    description         VARCHAR(255),
    year                INT,
    credits_required    INT,
    CONSTRAINT pk_specialisation PRIMARY KEY (specialisation_id),
    CONSTRAINT uk_specialisation_code UNIQUE (code)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- organisations : companies that make placement offers
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS organisations (
    id              INT             NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100)    NOT NULL,
    address         VARCHAR(255),
    CONSTRAINT pk_organisations PRIMARY KEY (id),
    CONSTRAINT uk_organisations_name UNIQUE (name)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- placement : an offer made by an organisation
--   minimum_grade NULL  => no minimum grade criteria
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS placement (
    id              INT             NOT NULL AUTO_INCREMENT,
    organisation_id INT             NOT NULL,
    profile         VARCHAR(100)    NOT NULL,
    description     VARCHAR(1000),
    intake          INT             NOT NULL,
    minimum_grade   DECIMAL(4, 2),
    CONSTRAINT pk_placement PRIMARY KEY (id),
    CONSTRAINT ck_placement_intake CHECK (intake > 0),
    CONSTRAINT ck_placement_minimum_grade
        CHECK (minimum_grade IS NULL OR (minimum_grade >= 0 AND minimum_grade <= 10))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- placement_filter : eligibility constraints of an offer
--   Each row restricts EITHER a domain OR a specialisation (exactly one).
--   No domain rows         => offer is open to all domains.
--   No specialisation rows => offer is open to all specialisations.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS placement_filter (
    id                  INT     NOT NULL AUTO_INCREMENT,
    placement_id        INT     NOT NULL,
    specialisation_id   INT,
    domain_id           INT,
    CONSTRAINT pk_placement_filter PRIMARY KEY (id),
    CONSTRAINT uk_placement_filter_domain UNIQUE (placement_id, domain_id),
    CONSTRAINT uk_placement_filter_specialisation UNIQUE (placement_id, specialisation_id),
    CONSTRAINT ck_placement_filter_exactly_one CHECK (
        (domain_id IS NOT NULL AND specialisation_id IS NULL)
        OR (domain_id IS NULL AND specialisation_id IS NOT NULL)
    )
) ENGINE = InnoDB;
