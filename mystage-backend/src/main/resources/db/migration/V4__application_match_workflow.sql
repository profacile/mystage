ALTER TABLE applications
    DROP CONSTRAINT IF EXISTS applications_status_check;

UPDATE applications
SET status = 'ACCEPTED_BY_COMPANY'
WHERE status = 'ACCEPTED';

ALTER TABLE applications
    ADD COLUMN admin_status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    ADD COLUMN admin_notes TEXT;

ALTER TABLE applications
    ADD CONSTRAINT applications_status_check
        CHECK (status IN (
            'PENDING',
            'REVIEWED',
            'ACCEPTED_BY_COMPANY',
            'MATCH_CONFIRMED',
            'REJECTED',
            'DECLINED_BY_STUDENT'
        )),
    ADD CONSTRAINT applications_admin_status_check
        CHECK (admin_status IN (
            'NOT_STARTED',
            'DOCUMENTS_REQUESTED',
            'DOCUMENTS_RECEIVED',
            'DOCUMENTS_VALIDATED',
            'BLOCKED'
        ));
