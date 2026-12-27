-- 基础版基线迁移（V1）：由 database/ 目录下的初始化脚本合并生成。
-- 全新空库直接执行 V1 建表；已有库由 flyway.baseline-on-migrate 基线到 V1 后继续执行 V2+。


-- =====================================================
-- 1. 用户表 (users)
-- 存储所有学习者用户的基本信息
-- =====================================================
CREATE TABLE `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `email` VARCHAR(255) NULL COMMENT '邮箱 (改为可空, 自动生成占位)',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `avatar_url` VARCHAR(500) NULL COMMENT '头像URL',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1活跃 2不活跃 3受限',
    `cefr_level` CHAR(2) NULL COMMENT 'CEFR等级: A1, A2, B1, B2, C1, C2',
    `total_study_hours` DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '总学习时长(小时)',
    `current_streak` INT NOT NULL DEFAULT 0 COMMENT '当前连续学习天数',
    `longest_streak` INT NOT NULL DEFAULT 0 COMMENT '最长连续学习天数',
    `last_login_at` DATETIME NULL COMMENT '最后登录时间',
    `email_verified_at` DATETIME NULL COMMENT '邮箱验证时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 2. 用户详情表 (user_profiles)
-- 存储用户的详细扩展信息
-- =====================================================
CREATE TABLE `user_profiles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录唯一标识',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `display_name` VARCHAR(100) NULL COMMENT '显示名称',
    `bio` TEXT NULL COMMENT '个人简介',
    `native_language` VARCHAR(50) NULL COMMENT '母语',
    `target_language` VARCHAR(50) NOT NULL DEFAULT 'en' COMMENT '目标语言',
    `subscription_type` VARCHAR(20) NOT NULL DEFAULT 'free' COMMENT '订阅类型: free, premium',
    `subscription_expires_at` DATETIME NULL COMMENT '订阅过期时间',
    `reading_ability` INT NOT NULL DEFAULT 0 COMMENT '阅读能力值(0-100)',
    `listening_ability` INT NOT NULL DEFAULT 0 COMMENT '听力能力值(0-100)',
    `speaking_ability` INT NOT NULL DEFAULT 0 COMMENT '口语能力值(0-100)',
    `writing_ability` INT NOT NULL DEFAULT 0 COMMENT '写作能力值(0-100)',
    `vocabulary_mastered` INT NOT NULL DEFAULT 0 COMMENT '掌握词汇数',
    `total_chapters_completed` INT NOT NULL DEFAULT 0 COMMENT '完成章节总数',
    `total_stories_completed` INT NOT NULL DEFAULT 0 COMMENT '完成故事总数',
    `daily_word_goal` INT NOT NULL DEFAULT 10 COMMENT '每日单词目标',
    `daily_study_goal_minutes` INT NOT NULL DEFAULT 30 COMMENT '每日学习目标(分钟)',
    `preferred_tags` JSON NULL COMMENT '偏好标签列表',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户详情表';

-- =====================================================
-- 3. 故事表 (stories)
-- 存储学习故事的基本信息
-- =====================================================
CREATE TABLE `stories` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '故事唯一标识',
    `title` VARCHAR(255) NOT NULL COMMENT '故事标题(英文)',
    `title_cn` VARCHAR(255) NULL COMMENT '故事标题(中文)',
    `description` TEXT NULL COMMENT '故事简介',
    `cover_image_url` VARCHAR(500) NULL COMMENT '封面图片URL',
    `cefr_level` CHAR(2) NOT NULL COMMENT 'CEFR等级',
    `category` VARCHAR(50) NOT NULL COMMENT '分类: business, campus, travel, dining, hotel, romance, sci-fi',
    `estimated_minutes` INT NOT NULL DEFAULT 30 COMMENT '预计学习时间(分钟)',
    `total_chapters` INT NOT NULL DEFAULT 0 COMMENT '章节总数',
    `author_id` BIGINT NULL COMMENT '作者ID',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1待审核 2已发布 3已下线',
    `published_at` DATETIME NULL COMMENT '发布时间',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞次数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_cefr_level` (`cefr_level`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_author_id` (`author_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='故事表';

-- =====================================================
-- 4. 章节表 (chapters)
-- 存储每个故事的章节内容
-- =====================================================
CREATE TABLE `chapters` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '章节唯一标识',
    `story_id` BIGINT NOT NULL COMMENT '所属故事ID',
    `chapter_number` INT NOT NULL COMMENT '章节编号',
    `title` VARCHAR(255) NOT NULL COMMENT '章节标题',
    `title_cn` VARCHAR(255) NULL COMMENT '章节标题(中文)',
    `order_index` INT NOT NULL COMMENT '排序索引',
    `reading_content_en` TEXT NULL COMMENT '阅读内容(英文)',
    `reading_content_cn` TEXT NULL COMMENT '阅读内容(中文)',
    `audio_url` VARCHAR(500) NULL COMMENT '音频文件URL',
    `subtitle_url` VARCHAR(500) NULL COMMENT '字幕文件URL',
    `ai_context_insight` TEXT NULL COMMENT 'AI上下文洞察',
    `cultural_tips` TEXT NULL COMMENT '文化提示',
    `estimated_minutes` INT NOT NULL DEFAULT 15 COMMENT '预计学习时间(分钟)',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0草稿 1已完成 2已发布',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_story_id` (`story_id`),
    UNIQUE KEY `uk_story_chapter` (`story_id`, `chapter_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='章节表';

-- =====================================================
-- 5. 词汇表 (vocabulary)
-- 存储所有词汇及其释义
-- =====================================================
CREATE TABLE `vocabulary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '词汇唯一标识',
    `word` VARCHAR(100) NOT NULL COMMENT '单词',
    `phonetic` VARCHAR(100) NULL COMMENT '音标',
    `word_type` VARCHAR(20) NULL COMMENT '词性: noun, verb, adj., adv. 等',
    `cefr_level` CHAR(2) NULL COMMENT 'CEFR等级',
    `meaning_cn` VARCHAR(255) NOT NULL COMMENT '中文释义',
    `meaning_en` TEXT NULL COMMENT '英文释义',
    `example_sentence` TEXT NULL COMMENT '例句',
    `example_translation` TEXT NULL COMMENT '例句翻译',
    `collocations` JSON NULL COMMENT '搭配词',
    `synonyms` JSON NULL COMMENT '同义词',
    `audio_url` VARCHAR(500) NULL COMMENT '发音音频URL',
    `story_id` BIGINT NULL COMMENT '关联故事ID',
    `chapter_id` BIGINT NULL COMMENT '关联章节ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_word` (`word`),
    KEY `idx_cefr_level` (`cefr_level`),
    KEY `idx_story_id` (`story_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='词汇表';

-- =====================================================
-- 6. 用户生词收藏表 (user_word_collection)
-- 用户收藏的单词记录
-- =====================================================
CREATE TABLE `user_word_collection` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录唯一标识',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `vocabulary_id` BIGINT NOT NULL COMMENT '词汇ID',
    `source_type` VARCHAR(20) NOT NULL COMMENT '来源类型: reading, listening, speaking, writing',
    `source_story_id` BIGINT NULL COMMENT '来源故事ID',
    `source_chapter_id` BIGINT NULL COMMENT '来源章节ID',
    `is_reviewed` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已复习',
    `mastery_level` INT NOT NULL DEFAULT 0 COMMENT '掌握程度(0-5)',
    `collected_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `last_reviewed_at` DATETIME NULL COMMENT '最后复习时间',
    `next_review_at` DATETIME NULL COMMENT '下次复习时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_vocabulary` (`user_id`, `vocabulary_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_vocabulary_id` (`vocabulary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户生词收藏表';

-- =====================================================
-- 7. 用户学习进度表 (user_learning_progress)
-- 跟踪用户在学习旅程中的进度
-- =====================================================
CREATE TABLE `user_learning_progress` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录唯一标识',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `story_id` BIGINT NOT NULL COMMENT '故事ID',
    `chapter_id` BIGINT NOT NULL COMMENT '章节ID',
    `current_step` VARCHAR(20) NOT NULL DEFAULT 'reading' COMMENT '当前步骤: reading, listening, speaking, writing, completed',
    `progress_percentage` INT NOT NULL DEFAULT 0 COMMENT '进度百分比(0-100)',
    `reading_completed` TINYINT NOT NULL DEFAULT 0 COMMENT '阅读是否完成',
    `listening_score` INT NULL COMMENT '听力得分',
    `speaking_score` INT NULL COMMENT '口语得分',
    `writing_score` INT NULL COMMENT '写作得分',
    `time_spent_minutes` INT NOT NULL DEFAULT 0 COMMENT '花费时间(分钟)',
    `started_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始学习时间',
    `completed_at` DATETIME NULL COMMENT '完成时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_chapter` (`user_id`, `story_id`, `chapter_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_story_id` (`story_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户学习进度表';

-- =====================================================
-- 8. 用户学习记录表 (user_study_records)
-- 记录用户的学习行为历史
-- =====================================================
CREATE TABLE `user_study_records` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录唯一标识',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `story_id` BIGINT NULL COMMENT '故事ID',
    `chapter_id` BIGINT NULL COMMENT '章节ID',
    `activity_type` VARCHAR(30) NOT NULL COMMENT '活动类型',
    `activity_details` JSON NULL COMMENT '活动详情',
    `duration_minutes` INT NOT NULL DEFAULT 0 COMMENT '持续时间(分钟)',
    `study_date` DATE NOT NULL COMMENT '学习日期',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_study_date` (`study_date`),
    KEY `idx_user_date` (`user_id`, `study_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户学习记录表';

-- =====================================================
-- 9. 故事评论表 (story_reviews)
-- 用户对故事的评论
-- =====================================================
CREATE TABLE `story_reviews` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论唯一标识',
    `story_id` BIGINT NOT NULL COMMENT '故事ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `rating` INT NOT NULL COMMENT '评分(1-5)',
    `content` TEXT NULL COMMENT '评论内容',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0待审核 1已发布 2已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_story_id` (`story_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='故事评论表';

-- =====================================================
-- 10. 管理员表 (admin_users)
-- 存储后台管理员信息
-- =====================================================
CREATE TABLE `admin_users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员唯一标识',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `email` VARCHAR(255) NOT NULL COMMENT '邮箱',
    `password_hash` VARCHAR(255) NOT NULL COMMENT '密码哈希',
    `display_name` VARCHAR(100) NULL COMMENT '显示名称',
    `avatar_url` VARCHAR(500) NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL COMMENT '角色: super_admin, content_admin, user_admin',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1正常 2禁用',
    `last_login_at` DATETIME NULL COMMENT '最后登录时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- =====================================================
-- 11. 审计日志表 (audit_logs)
-- 记录后台管理操作日志
-- =====================================================
CREATE TABLE `audit_logs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志唯一标识',
    `admin_id` BIGINT NULL COMMENT '管理员ID',
    `action` VARCHAR(50) NOT NULL COMMENT '操作类型',
    `target_type` VARCHAR(50) NULL COMMENT '目标类型',
    `target_id` BIGINT NULL COMMENT '目标ID',
    `details` JSON NULL COMMENT '操作的详细数据',
    `ip_address` VARCHAR(45) NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(500) NULL COMMENT '用户代理',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`),
    KEY `idx_action` (`action`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- =====================================================
-- 脚本执行完成
-- =====================================================
-- =====================================================
-- 语镜 Spark 学习平台 - 索引创建脚本
-- 创建时间: 2026-07-18
-- =====================================================


-- =====================================================
-- 为 users 表添加额外索引
-- =====================================================
CREATE INDEX `idx_status` ON `users` (`status`);
CREATE INDEX `idx_cefr_level` ON `users` (`cefr_level`);
CREATE INDEX `idx_last_login_at` ON `users` (`last_login_at`);
CREATE INDEX `idx_created_at` ON `users` (`created_at`);

-- =====================================================
-- 为 stories 表添加额外索引
-- =====================================================
CREATE INDEX `idx_published_at` ON `stories` (`published_at`);
CREATE INDEX `idx_view_count` ON `stories` (`view_count`);
CREATE INDEX `idx_like_count` ON `stories` (`like_count`);
CREATE INDEX `idx_cefr_category` ON `stories` (`cefr_level`, `category`);
CREATE INDEX `idx_author_status` ON `stories` (`author_id`, `status`);

-- =====================================================
-- 为 chapters 表添加额外索引
-- =====================================================
CREATE INDEX `idx_order_index` ON `chapters` (`story_id`, `order_index`);
CREATE INDEX `idx_status` ON `chapters` (`status`);
CREATE INDEX `idx_created_at` ON `chapters` (`created_at`);

-- =====================================================
-- 为 vocabulary 表添加额外索引
-- =====================================================
CREATE INDEX `idx_word_cefr` ON `vocabulary` (`word`, `cefr_level`);
CREATE INDEX `idx_chapter_id` ON `vocabulary` (`chapter_id`);

-- =====================================================
-- 为 user_word_collection 表添加额外索引
-- =====================================================
CREATE INDEX `idx_source` ON `user_word_collection` (`source_type`, `source_story_id`);
CREATE INDEX `idx_review_status` ON `user_word_collection` (`is_reviewed`, `mastery_level`);
CREATE INDEX `idx_next_review` ON `user_word_collection` (`next_review_at`);
CREATE INDEX `idx_collected_at` ON `user_word_collection` (`collected_at`);

-- =====================================================
-- 为 user_learning_progress 表添加额外索引
-- =====================================================
CREATE INDEX `idx_current_step` ON `user_learning_progress` (`current_step`);
CREATE INDEX `idx_progress_pct` ON `user_learning_progress` (`progress_percentage`);
CREATE INDEX `idx_started_at` ON `user_learning_progress` (`started_at`);
CREATE INDEX `idx_completed_at` ON `user_learning_progress` (`completed_at`);

-- =====================================================
-- 为 user_study_records 表添加额外索引
-- =====================================================
CREATE INDEX `idx_activity_type` ON `user_study_records` (`activity_type`);
CREATE INDEX `idx_story_id` ON `user_study_records` (`story_id`);
CREATE INDEX `idx_chapter_id` ON `user_study_records` (`chapter_id`);

-- =====================================================
-- 为 story_reviews 表添加额外索引
-- =====================================================
CREATE INDEX `idx_rating` ON `story_reviews` (`rating`);
CREATE INDEX `idx_status` ON `story_reviews` (`status`);
CREATE INDEX `idx_created_at` ON `story_reviews` (`created_at`);

-- =====================================================
-- 为 user_profiles 表添加索引
-- =====================================================
CREATE INDEX `idx_subscription_type` ON `user_profiles` (`subscription_type`);
CREATE INDEX `idx_native_language` ON `user_profiles` (`native_language`);

-- =====================================================
-- 为 admin_users 表添加索引
-- =====================================================
CREATE INDEX `idx_role` ON `admin_users` (`role`);
CREATE INDEX `idx_status` ON `admin_users` (`status`);
CREATE INDEX `idx_last_login_at` ON `admin_users` (`last_login_at`);

-- =====================================================
-- 为 audit_logs 表添加额外索引
-- =====================================================
CREATE INDEX `idx_action_time` ON `audit_logs` (`action`, `created_at`);
CREATE INDEX `idx_ip_address` ON `audit_logs` (`ip_address`);

-- =====================================================
-- 索引创建完成
-- =====================================================
-- =====================================================
-- 语镜 Spark 学习平台 - 外键约束脚本
-- 创建时间: 2026-07-18
-- =====================================================


-- =====================================================
-- 为 user_profiles 表添加外键约束
-- =====================================================
ALTER TABLE `user_profiles`
    ADD CONSTRAINT `fk_user_profiles_user`
        FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 stories 表添加外键约束
-- =====================================================
ALTER TABLE `stories`
    ADD CONSTRAINT `fk_stories_author`
        FOREIGN KEY (`author_id`) REFERENCES `admin_users` (`id`)
        ON DELETE SET NULL
        ON UPDATE CASCADE;

-- =====================================================
-- 为 chapters 表添加外键约束
-- =====================================================
ALTER TABLE `chapters`
    ADD CONSTRAINT `fk_chapters_story`
        FOREIGN KEY (`story_id`) REFERENCES `stories` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 vocabulary 表添加外键约束
-- =====================================================
ALTER TABLE `vocabulary`
    ADD CONSTRAINT `fk_vocabulary_story`
        FOREIGN KEY (`story_id`) REFERENCES `stories` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_vocabulary_chapter`
        FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 user_word_collection 表添加外键约束
-- =====================================================
ALTER TABLE `user_word_collection`
    ADD CONSTRAINT `fk_user_word_collection_user`
        FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_user_word_collection_vocabulary`
        FOREIGN KEY (`vocabulary_id`) REFERENCES `vocabulary` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 user_learning_progress 表添加外键约束
-- =====================================================
ALTER TABLE `user_learning_progress`
    ADD CONSTRAINT `fk_user_learning_progress_user`
        FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_user_learning_progress_story`
        FOREIGN KEY (`story_id`) REFERENCES `stories` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_user_learning_progress_chapter`
        FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 user_study_records 表添加外键约束
-- =====================================================
ALTER TABLE `user_study_records`
    ADD CONSTRAINT `fk_user_study_records_user`
        FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_user_study_records_story`
        FOREIGN KEY (`story_id`) REFERENCES `stories` (`id`)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_user_study_records_chapter`
        FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`id`)
        ON DELETE SET NULL
        ON UPDATE CASCADE;

-- =====================================================
-- 为 story_reviews 表添加外键约束
-- =====================================================
ALTER TABLE `story_reviews`
    ADD CONSTRAINT `fk_story_reviews_story`
        FOREIGN KEY (`story_id`) REFERENCES `stories` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    ADD CONSTRAINT `fk_story_reviews_user`
        FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE;

-- =====================================================
-- 为 audit_logs 表添加外键约束
-- =====================================================
ALTER TABLE `audit_logs`
    ADD CONSTRAINT `fk_audit_logs_admin`
        FOREIGN KEY (`admin_id`) REFERENCES `admin_users` (`id`)
        ON DELETE SET NULL
        ON UPDATE CASCADE;

-- =====================================================
-- 外键约束创建完成
-- =====================================================
-- =====================================================
-- 语镜 Spark 学习平台 - 补充表结构脚本
-- 补齐 01_schema.sql 缺失的表:
--   achievements, user_achievements, notifications,
--   story_favorites, diagnostic_questions
-- 字符集: utf8mb4
-- =====================================================


-- 成就定义表
CREATE TABLE `achievements` (
    `id` VARCHAR(20) NOT NULL COMMENT '成就ID,例如 b1 / b7',
    `name` VARCHAR(100) NOT NULL COMMENT '成就名称',
    `description` TEXT NULL,
    `icon` VARCHAR(20) NULL,
    `category` VARCHAR(30) NULL COMMENT 'learning / persistence / social / special',
    `rarity` VARCHAR(20) NOT NULL DEFAULT 'common',
    `xp` INT NOT NULL DEFAULT 0,
    `requirement` VARCHAR(255) NULL COMMENT '未解锁时的提示语',
    `sort_order` INT NOT NULL DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成就定义表';

-- 用户成就解锁表
CREATE TABLE `user_achievements` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `achievement_id` VARCHAR(20) NOT NULL,
    `state` VARCHAR(20) NOT NULL DEFAULT 'locked' COMMENT 'locked / unlocked / in_progress',
    `progress` INT NOT NULL DEFAULT 0 COMMENT '0-100',
    `obtained_at` DATETIME NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_id`),
    KEY `idx_user_state` (`user_id`, `state`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户成就解锁表';

-- 用户通知表
CREATE TABLE `notifications` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `type` VARCHAR(30) NULL COMMENT 'reminder / system / achievement / new_story',
    `title` VARCHAR(255) NULL,
    `content` TEXT NULL,
    `icon` VARCHAR(50) NULL,
    `is_read` TINYINT NOT NULL DEFAULT 0,
    `read_at` DATETIME NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户通知表';

-- 用户故事收藏表
CREATE TABLE `story_favorites` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `story_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_story_fav` (`user_id`, `story_id`),
    KEY `idx_fav_user` (`user_id`),
    KEY `idx_fav_story` (`story_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户故事收藏表';

-- 能力诊断题库
CREATE TABLE `diagnostic_questions` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `story_icon` VARCHAR(20) NULL,
    `story_title` VARCHAR(255) NULL,
    `passage_title` VARCHAR(255) NULL,
    `chapter_num` VARCHAR(10) NULL,
    `passage` TEXT NULL,
    `translation` TEXT NULL,
    `question` TEXT NULL,
    `options` JSON NULL,
    `correct_index` INT NULL,
    `level` VARCHAR(2) NULL COMMENT 'A1 - C2',
    `explain` TEXT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_level_sort` (`level`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='诊断题库';