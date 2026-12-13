-- Rôle École / coordinateur de stage
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users
    ADD CONSTRAINT users_role_check CHECK (role IN ('STUDENT', 'COMPANY', 'ADMIN', 'SCHOOL'));

CREATE TABLE schools (
    id           BIGSERIAL    PRIMARY KEY,
    user_id      BIGINT       NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    name         VARCHAR(255) NOT NULL,
    city         VARCHAR(120),
    contact_name VARCHAR(160),
    phone        VARCHAR(40),
    website      VARCHAR(500),
    join_code    VARCHAR(12)  NOT NULL UNIQUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Rattachement volontaire d'un étudiant à son établissement (via le code école)
ALTER TABLE students
    ADD COLUMN school_id BIGINT REFERENCES schools(id) ON DELETE SET NULL;

CREATE INDEX idx_students_school ON students(school_id);
