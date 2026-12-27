ALTER TABLE user_stories
    ADD COLUMN learning_goal VARCHAR(500) NULL AFTER opening_chinese,
    ADD COLUMN target_phrases JSON NULL AFTER learning_goal,
    ADD COLUMN opening_choices JSON NULL AFTER target_phrases,
    ADD COLUMN row_version BIGINT NOT NULL DEFAULT 0 AFTER published_story_id;

UPDATE user_stories
SET target_phrases = JSON_ARRAY()
WHERE target_phrases IS NULL;

UPDATE user_stories
SET opening_choices = JSON_ARRAY()
WHERE opening_choices IS NULL;

ALTER TABLE user_stories
    MODIFY COLUMN target_phrases JSON NOT NULL,
    MODIFY COLUMN opening_choices JSON NOT NULL;

