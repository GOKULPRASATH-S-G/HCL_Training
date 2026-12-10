-- A. Student Table
CREATE TABLE student (
    student_id     INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL
);

-- B. Course Table
CREATE TABLE course (
    course_id   INT            GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    course_fee  NUMERIC(10, 2) NOT NULL,
    CONSTRAINT chk_course_fee_non_negative CHECK (course_fee >= 0)
);

-- C. Enrollment Table
CREATE TABLE enrollment (
    enrollment_id   INT         GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES student (student_id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES course (course_id) ON DELETE RESTRICT,
    CONSTRAINT chk_enrollment_status CHECK (status IN ('ENROLLED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id)
);

-- D. Payment Table
CREATE TABLE payment (
    payment_id     INT            GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id  INT            NOT NULL,
    amount         NUMERIC(10, 2) NOT NULL,
    payment_date   DATE           NOT NULL,
    payment_status VARCHAR(20)    NOT NULL,
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES enrollment (enrollment_id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED'))
);
