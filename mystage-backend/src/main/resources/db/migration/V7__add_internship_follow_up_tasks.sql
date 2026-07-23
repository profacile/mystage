CREATE TABLE internship_tasks (
    id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT,
    expected_deliverable TEXT,
    due_date DATE,
    position INTEGER NOT NULL DEFAULT 0,
    deliverable_url VARCHAR(500),
    student_comment TEXT,
    review_comment TEXT,
    submitted_at TIMESTAMP,
    reviewed_at TIMESTAMP,
    status VARCHAR(40) NOT NULL DEFAULT 'PLANNED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_internship_tasks_application
        FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
);

CREATE INDEX idx_internship_tasks_application_position
    ON internship_tasks(application_id, position, created_at);
