-- V5: library members. Email is unique (it is stored in lower case by the application).
CREATE TABLE members (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email     VARCHAR(255) NOT NULL,
    phone     VARCHAR(20)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_members_email UNIQUE (email)
);
