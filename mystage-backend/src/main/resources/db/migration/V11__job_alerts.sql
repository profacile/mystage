-- Date de publication des offres (les alertes n'envoient que les offres publiées depuis le dernier envoi)
ALTER TABLE internships ADD COLUMN published_at TIMESTAMP;
UPDATE internships SET published_at = updated_at WHERE status = 'PUBLISHED';
CREATE INDEX idx_internships_published_at ON internships(published_at);

-- Alertes e-mail sur une recherche enregistrée
CREATE TABLE job_alerts (
    id                 BIGSERIAL    PRIMARY KEY,
    student_id         BIGINT       NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    keyword            VARCHAR(120),
    sector             VARCHAR(100),
    location           VARCHAR(120),
    remote             VARCHAR(20)  CHECK (remote IS NULL OR remote IN ('FULL', 'HYBRID', 'ON_SITE')),
    internship_type    VARCHAR(20)  CHECK (internship_type IS NULL OR internship_type IN ('ACADEMIC', 'PROFESSIONAL', 'WORK_STUDY')),
    paid_only          BOOLEAN      NOT NULL DEFAULT FALSE,
    max_duration_weeks INT,
    frequency          VARCHAR(10)  NOT NULL DEFAULT 'DAILY' CHECK (frequency IN ('DAILY', 'WEEKLY')),
    last_sent_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    created_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_job_alerts_student ON job_alerts(student_id);
