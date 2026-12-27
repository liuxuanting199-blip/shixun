ALTER TABLE user_learning_progress
    ADD COLUMN listening_completed TINYINT NOT NULL DEFAULT 0 AFTER reading_completed,
    ADD COLUMN speaking_completed TINYINT NOT NULL DEFAULT 0 AFTER listening_completed,
    ADD COLUMN writing_completed TINYINT NOT NULL DEFAULT 0 AFTER speaking_completed;
