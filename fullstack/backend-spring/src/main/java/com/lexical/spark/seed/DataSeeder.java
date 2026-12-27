package com.lexical.spark.seed;

import com.lexical.spark.entity.Achievement;
import com.lexical.spark.entity.AdminUser;
import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.DiagnosticQuestion;
import com.lexical.spark.repository.AchievementRepository;
import com.lexical.spark.repository.AdminUserRepository;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.DiagnosticQuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时种子数据加载 + 数据清理
 * - 默认管理员账号
 * - 成就定义
 * - 诊断题库
 * - 清理历史硬编码且文件不存在的音频 URL (避免 500)
 */
@Component
@ConditionalOnProperty(prefix = "lexical.seed", name = "enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AdminUserRepository adminRepo;
    private final AchievementRepository achievementRepo;
    private final DiagnosticQuestionRepository diagnosticRepo;
    private final ChapterRepository chapterRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${lexical.admin.username}") private String adminUsername;
    @Value("${lexical.admin.password}") private String adminPassword;
    @Value("${lexical.admin.email}") private String adminEmail;
    @Value("${lexical.admin.display-name}") private String adminDisplayName;
    @Value("${lexical.admin.role}") private String adminRole;

    public DataSeeder(AdminUserRepository adminRepo,
                      AchievementRepository achievementRepo,
                      DiagnosticQuestionRepository diagnosticRepo,
                      ChapterRepository chapterRepo,
                      PasswordEncoder passwordEncoder) {
        this.adminRepo = adminRepo;
        this.achievementRepo = achievementRepo;
        this.diagnosticRepo = diagnosticRepo;
        this.chapterRepo = chapterRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedAchievements();
        seedDiagnosticQuestions();
        cleanupBrokenAudioUrls();
    }

    private void seedAdmin() {
        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("启用种子数据时必须通过 ADMIN_PASSWORD 设置管理员密码");
        }
        if (adminRepo.findByUsername(adminUsername).isPresent()) {
            log.info("管理员账号已存在: {}", adminUsername);
            return;
        }
        AdminUser admin = new AdminUser();
        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setDisplayName(adminDisplayName);
        admin.setRole(adminRole);
        admin.setStatus(1);
        adminRepo.save(admin);
        log.info("默认超级管理员已创建: {}", adminUsername);
    }

    private void seedAchievements() {
        List<Achievement> defs = List.of(
                ach("b1", "初学者", "完成第一次学习活动", "school", "learning", "common", 50, "完成任意章节的学习", 1),
                ach("b2", "词汇收藏家", "收集100个生词", "bookmark", "learning", "rare", 200, "累计收藏100个生词", 2),
                ach("b3", "章节征服者", "完成10个章节", "auto_stories", "learning", "rare", 300, "完成10个章节", 3),
                ach("b4", "连续学习者", "连续学习7天", "calendar_today", "persistence", "rare", 200, "连续学习7天", 4),
                ach("b5", "月度冠军", "连续学习30天", "whatshot", "persistence", "epic", 500, "连续学习30天", 5),
                ach("b6", "完美主义者", "在一次诊断中答对90%以上", "stars", "special", "epic", 800, "诊断正确率达到90%", 6),
                ach("b7", "社区分享者", "留下5条评论", "forum", "social", "common", 100, "留下5条评论", 7),
                ach("b8", "故事大师", "完成5个故事", "menu_book", "learning", "epic", 500, "完成5个完整故事", 8),
                ach("b9", "早起的鸟儿", "在早晨6点前完成3次学习", "wb_twilight", "special", "rare", 150, "早晨6点前学习3次", 9),
                ach("b10", "夜间学者", "在晚上10点后完成3次学习", "nights_stay", "special", "rare", 150, "夜间10点后学习3次", 10),
                ach("b11", "B1 攀登者", "通过 B1 等级诊断", "trending_up", "learning", "common", 200, "B1 诊断通过", 11),
                ach("b12", "B2 挑战者", "通过 B2 等级诊断", "trending_up", "learning", "rare", 400, "B2 诊断通过", 12),
                ach("b13", "C1 探险家", "通过 C1 等级诊断", "trending_up", "learning", "epic", 800, "C1 诊断通过", 13),
                ach("b14", "词汇大师", "掌握500个单词", "psychology", "learning", "epic", 1000, "掌握500个单词", 14),
                ach("b15", "故事收藏家", "收藏10个故事", "favorite", "special", "rare", 200, "收藏10个故事", 15),
                ach("b16", "社交蝴蝶", "评论获20个赞", "thumb_up", "social", "rare", 250, "获得20个评论点赞", 16),
                ach("b17", "传奇学者", "连续学习100天", "emoji_events", "persistence", "legendary", 2000, "连续学习100天", 17)
        );
        int created = 0;
        for (Achievement a : defs) {
            if (achievementRepo.findById(a.getId()).isEmpty()) {
                achievementRepo.save(a);
                created++;
            }
        }
        log.info("成就定义已就绪: 共 {} 项 (本次新增 {} 项)", defs.size(), created);
    }

    private Achievement ach(String id, String name, String desc, String icon, String cat, String rarity, int xp, String req, int sort) {
        Achievement a = new Achievement();
        a.setId(id);
        a.setName(name);
        a.setDescription(desc);
        a.setIcon(icon);
        a.setCategory(cat);
        a.setRarity(rarity);
        a.setXp(xp);
        a.setRequirement(req);
        a.setSortOrder(sort);
        return a;
    }

    private void seedDiagnosticQuestions() {
        // 旧版样例题将中文解释直接作为选项，无法真实衡量英语阅读能力。
        // 仅识别并升级这批可确定的历史样例；运营人员新增或编辑过的题库绝不覆盖。
        List<DiagnosticQuestion> existing = diagnosticRepo.findAll();
        boolean legacySample = existing.size() == 12 && existing.stream().anyMatch(question ->
                "Coffee Shop".equals(question.getStoryTitle())
                        && question.getOptions() != null
                        && question.getOptions().contains("询问价格"));
        if (!existing.isEmpty() && !legacySample) {
            log.info("诊断题已存在,跳过种子加载");
            return;
        }
        if (legacySample) {
            diagnosticRepo.deleteAll();
            log.info("检测到旧版中文选项样例题，已升级为英文阅读诊断题");
        }
        List<DiagnosticQuestion> defs = List.of(
                diag("A1", 1, "auto_stories", "Coffee Shop", "咖啡馆",
                        "Hi! Welcome to Sunrise Cafe. What can I get for you today?",
                        "嗨！欢迎来到日出咖啡馆。今天想喝点什么？",
                        "What does the barista ask?",
                        "[\"How much the drink costs\", \"What the customer would like to order\", \"When the customer plans to leave\", \"Which drink the barista recommends\"]",
                        1, "文末 'What can I get for you' 询问对方要点什么。"),
                diag("A2", 2, "directions_bus", "City Tour", "城市观光",
                        "Excuse me, could you tell me how to get to the museum?",
                        "打扰了，请问去博物馆怎么走？",
                        "What is the speaker asking?",
                        "[\"The time\", \"Directions\", \"The ticket price\", \"Opening hours\"]",
                        1, "'how to get to' 是询问方向/路线。"),
                diag("B1", 3, "school", "Campus", "校园",
                        "The professor announced that the deadline for the essay has been extended to next Friday.",
                        "教授宣布论文截止日期延长至下周五。",
                        "What happened to the deadline?",
                        "[\"It was cancelled\", \"It was moved earlier\", \"It was extended\", \"It stayed the same\"]",
                        2, "'has been extended' 意为'被延长'。"),
                diag("B2", 4, "work", "Office", "办公室",
                        "Our team has been collaborating on this project for six months, and we're finally ready to launch.",
                        "我们团队已经在这个项目上合作了六个月，终于准备发布。",
                        "What is the team's status?",
                        "[\"It has just started\", \"It is facing a problem\", \"It is ready to launch\", \"It has already finished\"]",
                        2, "'finally ready to launch' 表明准备发布。"),
                diag("C1", 5, "science", "Lab Notes", "实验室笔记",
                        "The findings corroborate the hypothesis that environmental factors significantly modulate behavioral patterns.",
                        "研究结果印证了环境因素显著调节行为模式的假设。",
                        "What does 'corroborate' mean?",
                        "[\"To contradict\", \"To support with evidence\", \"To question\", \"To ignore\"]",
                        1, "corroborate 意为'支持/印证'。"),
                diag("C2", 6, "auto_stories", "Late Night Library", "深夜图书馆",
                        "Her prose oscillates between the laconic and the prolix, embodying a quintessential postmodern ambivalence.",
                        "她的散文在简洁与冗长之间摇摆，体现了典型的后现代矛盾心理。",
                        "What does 'oscillates' most nearly mean?",
                        "[\"To gradually disappear\", \"To move back and forth between two things\", \"To move forward firmly\", \"To change completely\"]",
                        1, "oscillate 在两者之间摇摆。"),
                diag("B1", 7, "forum", "Community", "社区",
                        "I'd recommend taking a systematic approach rather than relying on sporadic bursts of effort.",
                        "我建议采用系统的方法，而不是依赖零星的努力。",
                        "What is being recommended?",
                        "[\"Improvising each time\", \"Using a systematic approach\", \"Keeping things unchanged\", \"Giving up\"]",
                        1, "'systematic approach' 系统方法。"),
                diag("B2", 8, "menu_book", "Reading Group", "读书会",
                        "The narrative juxtaposes the protagonist's internal monologue with the cacophony of urban life.",
                        "叙事将主人公的内心独白与城市的喧嚣并置。",
                        "What is 'juxtaposes' closest in meaning to?",
                        "[\"To confuse\", \"To place side by side for contrast\", \"To hide\", \"To blend into\"]",
                        1, "juxtapose 意为'并置对照'。"),
                diag("C1", 9, "psychology", "Self Reflection", "自我反思",
                        "Her ostensibly altruistic actions were, upon closer scrutiny, motivated by an unacknowledged need for validation.",
                        "她表面上利他主义的举动，经仔细审视，其实是由未被承认的寻求认可的需求所驱动。",
                        "What is the author's tone?",
                        "[\"Admiring\", \"Critical and analytical\", \"Neutral\", \"Sarcastic\"]",
                        1, "'upon closer scrutiny' 暗示审视/批判。"),
                diag("C2", 10, "groups", "Debate", "辩论",
                        "The motion, while ostensibly reasonable, conceals a pernicious undercurrent that, if left unchecked, would erode the very fabric of our civil discourse.",
                        "该动议表面上合理，却隐藏着有害的潜流，如不加以遏制，将侵蚀我们公民话语的根本结构。",
                        "What does 'pernicious' mean?",
                        "[\"Beneficial\", \"Harmful\", \"Neutral\", \"Interesting\"]",
                        1, "pernicious 意为'有害的'。"),
                diag("B2", 11, "business", "Negotiation", "商务谈判",
                        "We need to reach a consensus on the deliverables before we can proceed with the next phase.",
                        "我们需要就交付物达成一致，才能进入下一阶段。",
                        "What must happen first?",
                        "[\"Move to the next phase\", \"Reach agreement on the deliverables\", \"Redesign the project\", \"Cancel the project\"]",
                        1, "'reach a consensus on deliverables' 先达成共识。"),
                diag("A2", 12, "restaurant", "Dining", "用餐",
                        "I'd like to make a reservation for two people at seven o'clock this evening.",
                        "我想预订今晚七点两个人的位置。",
                        "What is being requested?",
                        "[\"Cancel a reservation\", \"Reserve a table\", \"Order food\", \"Pay the bill\"]",
                        1, "'make a reservation' 预订位置。")
        );

        for (int i = 0; i < defs.size(); i++) {
            DiagnosticQuestion q = defs.get(i);
            q.setSortOrder(i + 1);
            diagnosticRepo.save(q);
        }
        log.info("诊断题已就绪: {} 道", defs.size());
    }

    private DiagnosticQuestion diag(String level, int chap, String icon, String title, String titleCn,
                                    String passage, String translation, String question, String options,
                                    int correctIdx, String explain) {
        DiagnosticQuestion q = new DiagnosticQuestion();
        q.setLevel(level);
        q.setChapterNum("Ch" + chap);
        q.setStoryIcon(icon);
        q.setStoryTitle(title);
        q.setPassageTitle(titleCn);
        q.setPassage(passage);
        q.setTranslation(translation);
        q.setQuestion(question);
        q.setOptions(options);
        q.setCorrectIndex(correctIdx);
        q.setExplain(explain);
        return q;
    }

    /**
     * 清理历史 seed 数据中硬编码但文件不存在的音频 URL
     * (旧数据使用 /audio/*.mp3, 实际文件未提供 -> 用户端 / 后台 500)
     */
    private void cleanupBrokenAudioUrls() {
        List<Chapter> all = chapterRepo.findAll();
        int fixed = 0;
        for (Chapter c : all) {
            String url = c.getAudioUrl();
            if (url == null || url.isBlank()) continue;
            // 凡是 /audio/*.mp3 这类历史硬编码 URL 都视为失效, 置空让前端走 TTS 兜底
            if (url.startsWith("/audio/") || url.startsWith("/subtitles/")) {
                c.setAudioUrl(null);
                c.setSubtitleUrl(null);
                chapterRepo.save(c);
                fixed++;
            }
        }
        if (fixed > 0) {
            log.info("已清理 {} 个失效的硬编码音频 URL (改为 null, 前端走 TTS 兜底)", fixed);
        }
    }
}
