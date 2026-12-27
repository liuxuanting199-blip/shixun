ALTER TABLE user_profiles
    ADD COLUMN daily_reminder TINYINT(1) NOT NULL DEFAULT 1 AFTER streak_goal_days,
    ADD COLUMN reminder_time VARCHAR(5) NULL DEFAULT '20:00' AFTER daily_reminder,
    ADD COLUMN achievement_notify TINYINT(1) NOT NULL DEFAULT 1 AFTER reminder_time,
    ADD COLUMN weekly_report TINYINT(1) NOT NULL DEFAULT 0 AFTER achievement_notify;
