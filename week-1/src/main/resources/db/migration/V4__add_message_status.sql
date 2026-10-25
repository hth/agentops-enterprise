ALTER TABLE messages
    ADD COLUMN status VARCHAR(20)
        NOT NULL DEFAULT 'COMPLETED';

ALTER TABLE messages
    ADD CONSTRAINT chk_messages_status
        CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED'));