CREATE TABLE saved_internships (
    id            BIGSERIAL PRIMARY KEY,
    student_id    BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    internship_id BIGINT NOT NULL REFERENCES internships(id) ON DELETE CASCADE,
    CONSTRAINT uq_saved_student_internship UNIQUE (student_id, internship_id)
);

CREATE INDEX idx_saved_student ON saved_internships(student_id);