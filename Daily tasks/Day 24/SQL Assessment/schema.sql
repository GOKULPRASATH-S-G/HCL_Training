-- Clean drop order respecting dependencies for safe re-execution
DROP VIEW IF EXISTS available_pets_with_traits_view;
DROP TABLE IF EXISTS home_visit CASCADE;
DROP TABLE IF EXISTS adoption_application CASCADE;
DROP TABLE IF EXISTS pet_trait CASCADE;
DROP TABLE IF EXISTS adopter CASCADE;
DROP TABLE IF EXISTS pet CASCADE;

-- ============================================================================
-- 1. PET TABLE
-- Stores adoptable and adopted animals registered in the shelter.
-- ============================================================================
CREATE TABLE pet (
    pet_id          INT            GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_code        VARCHAR(20)    NOT NULL UNIQUE,
    pet_name        VARCHAR(80)    NOT NULL,
    species         VARCHAR(50)    NOT NULL,
    breed           VARCHAR(80)    NOT NULL,
    age_years       INT            NOT NULL,
    gender          VARCHAR(10)    NOT NULL,
    adoption_fee    NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    adoption_status VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    intake_date     DATE           NOT NULL,
    CONSTRAINT chk_pet_age_non_negative CHECK (age_years >= 0),
    CONSTRAINT chk_pet_gender           CHECK (gender IN ('MALE', 'FEMALE')),
    CONSTRAINT chk_pet_fee_non_negative CHECK (adoption_fee >= 0),
    CONSTRAINT chk_pet_adoption_status  CHECK (adoption_status IN ('AVAILABLE', 'ADOPTED'))
);

-- ============================================================================
-- 2. PET_TRAIT TABLE
-- Normalizes multi-valued behavioral traits (1NF & 3NF).
-- Deleting or updating a pet cascades automatically to its traits.
-- ============================================================================
CREATE TABLE pet_trait (
    trait_id   INT         GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id     INT         NOT NULL,
    trait_name VARCHAR(50) NOT NULL,
    CONSTRAINT fk_pet_trait_pet FOREIGN KEY (pet_id)
        REFERENCES pet (pet_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT uq_pet_trait_unique UNIQUE (pet_id, trait_name)
);

-- ============================================================================
-- 3. ADOPTER TABLE
-- Stores registered adopters/pet owners.
-- ============================================================================
CREATE TABLE adopter (
    adopter_id    INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    adopter_code  VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(25)  NOT NULL,
    city          VARCHAR(60)  NOT NULL,
    registered_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 4. ADOPTION_APPLICATION TABLE
-- Tracks applications submitted by adopters for specific pets.
-- Business Rule:
--   - Status supports SUBMITTED, UNDER_REVIEW (pending states), APPROVED,
--     REJECTED, and CANCELLED.
--   - A pet must NOT have multiple APPROVED adoption applications
--     (enforced via partial unique index uq_one_approved_app_per_pet).
--   - An adopter cannot hold multiple active (SUBMITTED/UNDER_REVIEW)
--     applications for the same pet simultaneously.
-- ============================================================================
CREATE TABLE adoption_application (
    application_id   INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_code VARCHAR(20)  NOT NULL UNIQUE,
    pet_id           INT          NOT NULL,
    adopter_id       INT          NOT NULL,
    application_date DATE         NOT NULL DEFAULT CURRENT_DATE,
    reason           VARCHAR(300) NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',
    review_notes     VARCHAR(300) NULL,
    CONSTRAINT fk_application_pet FOREIGN KEY (pet_id)
        REFERENCES pet (pet_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_application_adopter FOREIGN KEY (adopter_id)
        REFERENCES adopter (adopter_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_application_status CHECK (
        status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'CANCELLED')
    )
);

-- Enforce: At most ONE approved adoption application per pet
CREATE UNIQUE INDEX uq_one_approved_app_per_pet
    ON adoption_application (pet_id)
    WHERE status = 'APPROVED';

-- Enforce: At most ONE active pending application per adopter for a given pet
CREATE UNIQUE INDEX uq_one_active_app_per_adopter_pet
    ON adoption_application (pet_id, adopter_id)
    WHERE status IN ('SUBMITTED', 'UNDER_REVIEW');

-- ============================================================================
-- 5. HOME_VISIT TABLE
-- Tracks scheduled, completed, or cancelled home inspections for applications.
-- ============================================================================
CREATE TABLE home_visit (
    visit_id       INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id INT          NOT NULL,
    inspector_name VARCHAR(100) NOT NULL,
    scheduled_at   TIMESTAMP    NOT NULL,
    visit_status   VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    visit_notes    VARCHAR(300) NULL,
    CONSTRAINT fk_home_visit_application FOREIGN KEY (application_id)
        REFERENCES adoption_application (application_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_home_visit_status CHECK (
        visit_status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')
    )
);

-- ============================================================================
-- PERFORMANCE INDEXES & EXPLANATIONS
-- ============================================================================

-- Index 1: Composite index on pet(adoption_status, species)
-- Why needed: Adopters frequently browse AVAILABLE pets filtered by species.
-- Without this index, PostgreSQL performs a sequential scan of the pet table.
CREATE INDEX idx_pet_status_species
    ON pet (adoption_status, species);

-- Index 2: Index on adoption_application(adopter_id)
-- Why needed: Speeds up JOINs and lookups finding all applications submitted
-- by a specific adopter (PostgreSQL does not auto-index foreign key columns).
CREATE INDEX idx_application_adopter_id
    ON adoption_application (adopter_id);

-- Index 3: Composite index on adoption_application(pet_id, status)
-- Why needed: Accelerates counting/filtering applications per pet by status.
CREATE INDEX idx_application_pet_status
    ON adoption_application (pet_id, status);

-- Index 4: Composite index on home_visit(application_id, visit_status)
-- Why needed: Speeds up checks for COMPLETED home visits per application.
CREATE INDEX idx_home_visit_app_status
    ON home_visit (application_id, visit_status);

-- ============================================================================
-- DATABASE VIEW
-- ============================================================================

-- View: available_pets_with_traits_view
-- Displays all AVAILABLE pets along with their aggregated behavioral traits.
CREATE OR REPLACE VIEW available_pets_with_traits_view AS
SELECT p.pet_id,
       p.pet_code,
       p.pet_name,
       p.species,
       p.breed,
       p.age_years,
       p.gender,
       p.adoption_fee,
       p.intake_date,
       COALESCE(STRING_AGG(pt.trait_name, ', ' ORDER BY pt.trait_name), 'No traits recorded') AS traits
FROM pet p
LEFT JOIN pet_trait pt ON p.pet_id = pt.pet_id
WHERE p.adoption_status = 'AVAILABLE'
GROUP BY p.pet_id,
         p.pet_code,
         p.pet_name,
         p.species,
         p.breed,
         p.age_years,
         p.gender,
         p.adoption_fee,
         p.intake_date;
