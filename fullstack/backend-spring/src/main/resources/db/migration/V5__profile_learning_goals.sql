ALTER TABLE user_profiles
    ADD COLUMN weekly_study_goal_days INT NULL AFTER daily_study_goal_minutes,
    ADD COLUMN streak_goal_days INT NULL AFTER weekly_study_goal_days;
