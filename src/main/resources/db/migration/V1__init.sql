CREATE TABLE users (
    id         BIGSERIAL    PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL CHECK (role IN ('STUDENT', 'COMPANY', 'ADMIN')),
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE students (
    id              BIGSERIAL    PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    school          VARCHAR(255),
    field_of_study  VARCHAR(255),
    graduation_year INT,
    bio             TEXT,
    cv_url          VARCHAR(500)
);

CREATE TABLE student_skills (
    student_id BIGINT      NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    skill      VARCHAR(100) NOT NULL
);

CREATE TABLE companies (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     BIGINT       NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    sector      VARCHAR(100),
    size        VARCHAR(50),
    description TEXT,
    website     VARCHAR(500),
    logo_url    VARCHAR(500)
);

CREATE TABLE internships (
    id              BIGSERIAL   PRIMARY KEY,
    company_id      BIGINT      NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    title           VARCHAR(255) NOT NULL,
    description     TEXT         NOT NULL,
    location        VARCHAR(255),
    remote          VARCHAR(20)  NOT NULL CHECK (remote IN ('FULL', 'HYBRID', 'ON_SITE')),
    start_date      DATE,
    duration_weeks  INT,
    sector          VARCHAR(100),
    status          VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED'))
);

CREATE TABLE internship_skills (
    internship_id BIGINT       NOT NULL REFERENCES internships(id) ON DELETE CASCADE,
    skill         VARCHAR(100) NOT NULL
);

CREATE TABLE applications (
    id             BIGSERIAL   PRIMARY KEY,
    student_id     BIGINT      NOT NULL REFERENCES students(id)    ON DELETE CASCADE,
    internship_id  BIGINT      NOT NULL REFERENCES internships(id) ON DELETE CASCADE,
    cover_letter   TEXT,
    cv_url         VARCHAR(500),
    status         VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'REVIEWED', 'ACCEPTED', 'REJECTED')),
    applied_at     TIMESTAMP   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_application_student_internship UNIQUE (student_id, internship_id)
);

-- Index pour les recherches fréquentes
CREATE INDEX idx_internships_status   ON internships(status);
CREATE INDEX idx_internships_company  ON internships(company_id);
CREATE INDEX idx_internships_sector   ON internships(sector);
CREATE INDEX idx_applications_student ON applications(student_id);

-- Ajout des colonnes d'audit sur toutes les tables héritant de BaseEntity

ALTER TABLE users
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT NOW();

ALTER TABLE students
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT NOW();

ALTER TABLE companies
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT NOW();

ALTER TABLE internships
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT NOW();

ALTER TABLE applications
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT NOW();