ALTER TABLE applications
    DROP CONSTRAINT IF EXISTS applications_admin_status_check;

ALTER TABLE applications
    ADD CONSTRAINT applications_admin_status_check
        CHECK (admin_status IN (
            'NOT_STARTED',
            'CONTACTED_BOTH',
            'DOCUMENTS_REQUESTED',
            'DOCUMENTS_RECEIVED',
            'DOCUMENTS_VALIDATED',
            'READY_TO_START',
            'BLOCKED'
        ));
