ALTER TABLE internships
    ADD COLUMN internship_type      VARCHAR(20) NOT NULL DEFAULT 'ACADEMIC'
        CHECK (internship_type IN ('ACADEMIC', 'PROFESSIONAL', 'WORK_STUDY')),
    ADD COLUMN paid                 BOOLEAN     NOT NULL DEFAULT FALSE,
    ADD COLUMN monthly_compensation INT CHECK (monthly_compensation IS NULL OR monthly_compensation >= 0);

CREATE INDEX idx_internships_type ON internships(internship_type);
