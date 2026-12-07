-- 1. Pets Table
CREATE TABLE pets (
    pet_id          INT            PRIMARY KEY,
    name            VARCHAR(80)    NOT NULL,
    species         VARCHAR(40)    NOT NULL,
    breed           VARCHAR(80)    NOT NULL,
    age             INT            NOT NULL,
    weight_kg       DECIMAL(5, 2)  NOT NULL,
    adoption_fee    DECIMAL(8, 2)  NOT NULL,
    is_vaccinated   BOOLEAN        NOT NULL DEFAULT FALSE,
    adoption_status VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    intake_date     DATE           NOT NULL,
    owner_name      VARCHAR(100)   NULL
);

-- 2. Adopters Table
CREATE TABLE adopters (
    adopter_id    INT           PRIMARY KEY,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(120)  NOT NULL UNIQUE,
    phone         VARCHAR(20)   NOT NULL,
    city          VARCHAR(60)   NOT NULL,
    is_verified   BOOLEAN       NOT NULL DEFAULT FALSE,
    registered_at DATETIME      NOT NULL
);

-- 3. Veterinary Appointments Table
CREATE TABLE appointments (
    appointment_id       INT            PRIMARY KEY,
    pet_id               INT            NOT NULL,
    adopter_id           INT            NULL,
    vet_name             VARCHAR(100)   NOT NULL,
    visit_reason         VARCHAR(200)   NOT NULL,
    consultation_fee     DECIMAL(8, 2)  NOT NULL,
    appointment_datetime DATETIME       NOT NULL,
    is_completed         BOOLEAN        NOT NULL DEFAULT FALSE,
    notes                VARCHAR(250)   NULL,
    FOREIGN KEY (pet_id)     REFERENCES pets (pet_id),
    FOREIGN KEY (adopter_id) REFERENCES adopters (adopter_id)
);
