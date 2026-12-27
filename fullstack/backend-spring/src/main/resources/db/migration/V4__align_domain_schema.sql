-- MySQL 8.0 has no ADD COLUMN IF NOT EXISTS. Each prepared statement keeps this migration
-- safe for legacy databases that were previously changed by Hibernate ddl-auto=update.

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'subtitle') = 0,
    'ALTER TABLE stories ADD COLUMN subtitle VARCHAR(500) NULL AFTER title_cn', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'difficulty') = 0,
    'ALTER TABLE stories ADD COLUMN difficulty INT NOT NULL DEFAULT 1 AFTER category', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'students_count') = 0,
    'ALTER TABLE stories ADD COLUMN students_count INT NOT NULL DEFAULT 0 AFTER like_count', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'rating') = 0,
    'ALTER TABLE stories ADD COLUMN rating DECIMAL(3,2) NOT NULL DEFAULT 0.00 AFTER students_count', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'review_count') = 0,
    'ALTER TABLE stories ADD COLUMN review_count INT NOT NULL DEFAULT 0 AFTER rating', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'tags') = 0,
    'ALTER TABLE stories ADD COLUMN tags JSON NULL AFTER review_count', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'objectives') = 0,
    'ALTER TABLE stories ADD COLUMN objectives JSON NULL AFTER tags', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'audience') = 0,
    'ALTER TABLE stories ADD COLUMN audience JSON NULL AFTER objectives', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'stories' AND column_name = 'level_color') = 0,
    'ALTER TABLE stories ADD COLUMN level_color VARCHAR(20) NULL AFTER audience', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_profiles' AND column_name = 'gender') = 0,
    'ALTER TABLE user_profiles ADD COLUMN gender VARCHAR(20) NULL AFTER bio', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_profiles' AND column_name = 'birthday') = 0,
    'ALTER TABLE user_profiles ADD COLUMN birthday DATE NULL AFTER gender', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_profiles' AND column_name = 'difficulty_preference') = 0,
    'ALTER TABLE user_profiles ADD COLUMN difficulty_preference VARCHAR(20) NULL AFTER preferred_tags', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_profiles' AND column_name = 'ai_grading_enabled') = 0,
    'ALTER TABLE user_profiles ADD COLUMN ai_grading_enabled TINYINT(1) NOT NULL DEFAULT 1 AFTER difficulty_preference', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
