package com.lexical.spark.web;

import com.lexical.spark.entity.AdminUser;
import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.*;
import com.lexical.spark.service.FileUploadService;
import com.lexical.spark.service.WritingPromptService;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

/**
 * 管理端 Web 控制器 (服务端渲染, Thymeleaf)
 * - 苹果官网风格: 大量留白, 简洁, 高级感
 * - 配色贴合用户端 (primary #2650cf)
 */
@Controller
@RequestMapping("/admin")
@Profile("legacy-admin")
public class AdminWebController {

    private final AdminUserRepository adminRepo;
    private final UserRepository userRepo;
    private final StoryRepository storyRepo;
    private final ChapterRepository chapterRepo;
    private final VocabularyRepository vocabRepo;
    private final FileUploadService uploadService;
    private final WritingPromptService writingService;
    private final PasswordEncoder passwordEncoder;

    public AdminWebController(AdminUserRepository adminRepo,
                              UserRepository userRepo,
                              StoryRepository storyRepo,
                              ChapterRepository chapterRepo,
                              VocabularyRepository vocabRepo,
                              FileUploadService uploadService,
                              WritingPromptService writingService,
                              PasswordEncoder passwordEncoder) {
        this.adminRepo = adminRepo;
        this.userRepo = userRepo;
        this.storyRepo = storyRepo;
        this.chapterRepo = chapterRepo;
        this.vocabRepo = vocabRepo;
        this.uploadService = uploadService;
        this.writingService = writingService;
        this.passwordEncoder = passwordEncoder;
    }

    /* ====================== 登录 / 登出 ====================== */

    @GetMapping({"", "/", "/login"})
    public String loginPage(HttpSession session) {
        if (session.getAttribute("admin") != null) {
            return "redirect:/admin/dashboard";
        }
        return "admin/login";
    }

    @PostMapping("/doLogin")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        Optional<AdminUser> opt = adminRepo.findByUsername(username);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "账号或密码错误");
            return "redirect:/admin/login";
        }
        AdminUser admin = opt.get();
        boolean matched = passwordEncoder.matches(password, admin.getPasswordHash());
        if (!matched) {
            ra.addFlashAttribute("error", "账号或密码错误");
            return "redirect:/admin/login";
        }
        session.setAttribute("admin", admin);
        session.setAttribute("adminName", admin.getDisplayName() != null ? admin.getDisplayName() : admin.getUsername());
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    /* ====================== Dashboard ====================== */

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userCount", userRepo.count());
        stats.put("storyCount", storyRepo.count());
        stats.put("chapterCount", chapterRepo.count());
        stats.put("vocabCount", vocabRepo.count());
        stats.put("adminCount", adminRepo.count());

        model.addAttribute("stats", stats);
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/dashboard";
    }

    /* ====================== 故事管理 ====================== */

    @GetMapping("/stories")
    public String stories(HttpSession session, Model model,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String keyword) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        var pageable = PageRequest.of(Math.max(0, page - 1), pageSize, Sort.by(Sort.Direction.DESC, "id"));
        var pageResult = (keyword == null || keyword.isBlank())
                ? storyRepo.findAll(pageable)
                : storyRepo.findByTitleContainingIgnoreCaseOrTitleCnContainingIgnoreCase(keyword, keyword, pageable);

        model.addAttribute("stories", pageResult.getContent());
        model.addAttribute("totalStories", pageResult.getTotalElements());
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("activeNav", "stories");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/stories";
    }

    @GetMapping("/stories/new")
    public String newStoryPage(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("story", new Story());
        model.addAttribute("activeNav", "stories");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("isEdit", false);
        return "admin/story-form";
    }

    @GetMapping("/stories/{id}/edit")
    public String editStoryPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        Story story = storyRepo.findById(id).orElseThrow(() -> BusinessException.notFound("故事不存在"));
        model.addAttribute("story", story);
        model.addAttribute("activeNav", "stories");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("isEdit", true);
        return "admin/story-form";
    }

    @PostMapping("/stories/save")
    public String saveStory(@RequestParam(required = false) Long id,
                            @RequestParam String title,
                            @RequestParam(required = false) String titleCn,
                            @RequestParam(required = false) String subtitle,
                            @RequestParam(required = false) String description,
                            @RequestParam String cefrLevel,
                            @RequestParam String category,
                            @RequestParam(defaultValue = "30") Integer estimatedMinutes,
                            @RequestParam(defaultValue = "1") Integer difficulty,
                            @RequestParam(defaultValue = "0") Integer status,
                            @RequestParam(required = false) String levelColor,
                            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
                            @RequestParam(value = "coverImageUrl", required = false) String coverImageUrl,
                            HttpSession session,
                            RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";

        try {
            Story story = (id == null) ? new Story() : storyRepo.findById(id).orElseThrow(() -> BusinessException.notFound("故事不存在"));
            story.setTitle(title);
            story.setTitleCn(titleCn);
            story.setSubtitle(subtitle);
            story.setDescription(description);
            story.setCefrLevel(cefrLevel);
            story.setCategory(category);
            story.setEstimatedMinutes(estimatedMinutes);
            story.setDifficulty(difficulty);
            story.setStatus(status);
            story.setLevelColor(levelColor);

            // 封面处理: 优先使用上传的图片, 否则使用URL
            if (coverImage != null && !coverImage.isEmpty()) {
                String url = uploadService.uploadCover(coverImage);
                story.setCoverImageUrl(url);
            } else if (coverImageUrl != null && !coverImageUrl.isBlank()) {
                story.setCoverImageUrl(coverImageUrl);
            }

            if (status == 2 && story.getPublishedAt() == null) {
                story.setPublishedAt(java.time.LocalDateTime.now());
            }
            storyRepo.save(story);
            ra.addFlashAttribute("success", id == null ? "故事已创建" : "故事已更新");
            return "redirect:/admin/stories";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "保存失败: " + e.getMessage());
            return id == null ? "redirect:/admin/stories/new" : "redirect:/admin/stories/" + id + "/edit";
        }
    }

    @PostMapping("/stories/{id}/delete")
    public String deleteStory(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        try {
            storyRepo.deleteById(id);
            ra.addFlashAttribute("success", "故事已删除");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "删除失败: " + e.getMessage());
        }
        return "redirect:/admin/stories";
    }

    /* ====================== 章节管理 ====================== */

    @GetMapping("/chapters")
    public String chapters(HttpSession session, Model model,
                           @RequestParam(required = false) Long storyId,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "20") int pageSize) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        List<Story> allStories = storyRepo.findAll();
        model.addAttribute("allStories", allStories);
        model.addAttribute("selectedStoryId", storyId);
        model.addAttribute("activeNav", "chapters");
        model.addAttribute("adminName", session.getAttribute("adminName"));

        if (storyId != null) {
            List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
            model.addAttribute("chapters", chapters);
            model.addAttribute("story", storyRepo.findById(storyId).orElse(null));
        } else {
            model.addAttribute("chapters", List.of());
        }
        return "admin/chapters";
    }

    @GetMapping("/chapters/new")
    public String newChapterPage(@RequestParam Long storyId, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        Story story = storyRepo.findById(storyId).orElseThrow(() -> BusinessException.notFound("故事不存在"));
        Chapter chapter = new Chapter();
        chapter.setStoryId(storyId);
        chapter.setOrderIndex(1);
        model.addAttribute("chapter", chapter);
        model.addAttribute("story", story);
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "chapters");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/chapter-form";
    }

    @GetMapping("/chapters/{id}/edit")
    public String editChapterPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        Chapter chapter = chapterRepo.findById(id).orElseThrow(() -> BusinessException.notFound("章节不存在"));
        Story story = storyRepo.findById(chapter.getStoryId()).orElse(null);
        model.addAttribute("chapter", chapter);
        model.addAttribute("story", story);
        model.addAttribute("isEdit", true);
        model.addAttribute("activeNav", "chapters");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/chapter-form";
    }

    @PostMapping("/chapters/save")
    public String saveChapter(@RequestParam(required = false) Long id,
                              @RequestParam Long storyId,
                              @RequestParam Integer chapterNumber,
                              @RequestParam String title,
                              @RequestParam(required = false) String titleCn,
                              @RequestParam(required = false) String readingContentEn,
                              @RequestParam(required = false) String readingContentCn,
                              @RequestParam(required = false) String aiContextInsight,
                              @RequestParam(required = false) String culturalTips,
                              @RequestParam(defaultValue = "15") Integer estimatedMinutes,
                              @RequestParam(defaultValue = "1") Integer status,
                              @RequestParam(value = "audioFile", required = false) MultipartFile audioFile,
                              @RequestParam(value = "audioUrl", required = false) String audioUrl,
                              HttpSession session,
                              RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";

        try {
            Chapter chapter = (id == null) ? new Chapter() : chapterRepo.findById(id).orElseThrow(() -> BusinessException.notFound("章节不存在"));
            chapter.setStoryId(storyId);
            chapter.setChapterNumber(chapterNumber);
            chapter.setOrderIndex(chapterNumber);
            chapter.setTitle(title);
            chapter.setTitleCn(titleCn);
            chapter.setReadingContentEn(readingContentEn);
            chapter.setReadingContentCn(readingContentCn);
            chapter.setAiContextInsight(aiContextInsight);
            chapter.setCulturalTips(culturalTips);
            chapter.setEstimatedMinutes(estimatedMinutes);
            chapter.setStatus(status);

            // 音频处理: 上传文件优先, 否则使用URL
            if (audioFile != null && !audioFile.isEmpty()) {
                String url = uploadService.uploadAudio(audioFile);
                chapter.setAudioUrl(url);
            } else if (audioUrl != null && !audioUrl.isBlank()) {
                chapter.setAudioUrl(audioUrl);
            }

            chapterRepo.save(chapter);
            ra.addFlashAttribute("success", id == null ? "章节已创建" : "章节已更新");
            return "redirect:/admin/chapters?storyId=" + storyId;
        } catch (Exception e) {
            ra.addFlashAttribute("error", "保存失败: " + e.getMessage());
            return id == null ? "redirect:/admin/chapters/new?storyId=" + storyId : "redirect:/admin/chapters/" + id + "/edit";
        }
    }

    @PostMapping("/chapters/{id}/delete")
    public String deleteChapter(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        Chapter chapter = chapterRepo.findById(id).orElseThrow(() -> BusinessException.notFound("章节不存在"));
        Long storyId = chapter.getStoryId();
        try {
            chapterRepo.deleteById(id);
            ra.addFlashAttribute("success", "章节已删除");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "删除失败: " + e.getMessage());
        }
        return "redirect:/admin/chapters?storyId=" + storyId;
    }

    /* ====================== 词汇管理 ====================== */

    @GetMapping("/vocabulary")
    public String vocabulary(HttpSession session, Model model,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "20") int pageSize,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String storyId) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("activeNav", "vocabulary");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("allStories", storyRepo.findAll());

        List<Vocabulary> vocabList;
        if (storyId != null && !storyId.isBlank()) {
            try {
                Long sid = Long.parseLong(storyId);
                vocabList = vocabRepo.findByStoryId(sid);
            } catch (NumberFormatException e) {
                vocabList = vocabRepo.findAll();
            }
        } else if (keyword != null && !keyword.isBlank()) {
            vocabList = vocabRepo.findByWordContainingIgnoreCase(keyword);
        } else {
            var pageable = PageRequest.of(0, 200);
            vocabList = vocabRepo.findAll(pageable).getContent();
        }
        model.addAttribute("vocabList", vocabList);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStoryId", storyId);
        return "admin/vocabulary";
    }

    @GetMapping("/vocabulary/new")
    public String newVocabPage(HttpSession session, Model model) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("vocab", new Vocabulary());
        model.addAttribute("allStories", storyRepo.findAll());
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "vocabulary");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/vocab-form";
    }

    @PostMapping("/vocabulary/save")
    public String saveVocab(@RequestParam(required = false) Long id,
                            @RequestParam String word,
                            @RequestParam(required = false) String phonetic,
                            @RequestParam(required = false) String wordType,
                            @RequestParam(required = false) String cefrLevel,
                            @RequestParam String meaningCn,
                            @RequestParam(required = false) String meaningEn,
                            @RequestParam(required = false) String exampleSentence,
                            @RequestParam(required = false) String exampleTranslation,
                            @RequestParam(required = false) Long storyId,
                            @RequestParam(required = false) Long chapterId,
                            HttpSession session,
                            RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        try {
            Vocabulary v = (id == null) ? new Vocabulary() : vocabRepo.findById(id).orElseThrow(() -> BusinessException.notFound("词汇不存在"));
            v.setWord(word);
            v.setPhonetic(phonetic);
            v.setWordType(wordType);
            v.setCefrLevel(cefrLevel);
            v.setMeaningCn(meaningCn);
            v.setMeaningEn(meaningEn);
            v.setExampleSentence(exampleSentence);
            v.setExampleTranslation(exampleTranslation);
            v.setStoryId(storyId);
            v.setChapterId(chapterId);
            vocabRepo.save(v);
            ra.addFlashAttribute("success", id == null ? "词汇已创建" : "词汇已更新");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "保存失败: " + e.getMessage());
        }
        return "redirect:/admin/vocabulary";
    }

    @PostMapping("/vocabulary/{id}/delete")
    public String deleteVocab(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        try {
            vocabRepo.deleteById(id);
            ra.addFlashAttribute("success", "词汇已删除");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "删除失败: " + e.getMessage());
        }
        return "redirect:/admin/vocabulary";
    }

    /* ====================== 听力/口语/重要句子(只读浏览) ====================== */

    @GetMapping("/listening")
    public String listening(HttpSession session, Model model,
                            @RequestParam(required = false) Long storyId) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("activeNav", "listening");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("allStories", storyRepo.findAll());
        model.addAttribute("selectedStoryId", storyId);
        if (storyId != null) {
            List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
            model.addAttribute("chapters", chapters);
            model.addAttribute("story", storyRepo.findById(storyId).orElse(null));
        } else {
            model.addAttribute("chapters", List.of());
        }
        return "admin/listening";
    }

    @GetMapping("/speaking")
    public String speaking(HttpSession session, Model model,
                           @RequestParam(required = false) Long storyId) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("activeNav", "speaking");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("allStories", storyRepo.findAll());
        model.addAttribute("selectedStoryId", storyId);
        if (storyId != null) {
            List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
            model.addAttribute("chapters", chapters);
            model.addAttribute("story", storyRepo.findById(storyId).orElse(null));
        } else {
            model.addAttribute("chapters", List.of());
        }
        return "admin/speaking";
    }

    @GetMapping("/sentences")
    public String sentences(HttpSession session, Model model,
                            @RequestParam(required = false) Long storyId) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("activeNav", "sentences");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        List<Story> stories = storyRepo.findAll();
        model.addAttribute("allStories", stories);

        // 没有指定 storyId 时, 默认展示第一本故事 (避免页面空白)
        if (storyId == null && !stories.isEmpty()) {
            storyId = stories.get(0).getId();
        }

        Map<String, Object> extracted;
        if (storyId != null) {
            Story story = storyRepo.findById(storyId).orElse(null);
            List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
            extracted = writingService.extractImportantSentences(chapters, 10);
            model.addAttribute("story", story);
        } else {
            extracted = Map.of("sentences", List.of(), "total", 0);
        }
        model.addAttribute("extracted", extracted);
        model.addAttribute("selectedStoryId", storyId);
        return "admin/sentences";
    }

    /* ====================== 写作 (随机生成) ====================== */

    @GetMapping("/writing")
    public String writing(HttpSession session, Model model,
                          @RequestParam(required = false) Long storyId,
                          @RequestParam(required = false) Long chapterId) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        model.addAttribute("activeNav", "writing");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        model.addAttribute("allStories", storyRepo.findAll());
        model.addAttribute("selectedStoryId", storyId);

        if (storyId != null) {
            Story story = storyRepo.findById(storyId).orElse(null);
            List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
            model.addAttribute("chapters", chapters);
            model.addAttribute("story", story);
            if (!chapters.isEmpty()) {
                Long targetChapterId = chapterId != null ? chapterId : chapters.get(0).getId();
                Chapter chapter = chapters.stream().filter(c -> c.getId().equals(targetChapterId)).findFirst().orElse(chapters.get(0));
                Map<String, Object> prompt = writingService.generatePrompt(story, chapter);
                model.addAttribute("chapter", chapter);
                model.addAttribute("prompt", prompt);
            }
        }
        return "admin/writing";
    }

    /* ====================== 用户管理 ====================== */

    @GetMapping("/users")
    public String users(HttpSession session, Model model,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int pageSize) {
        if (session.getAttribute("admin") == null) return "redirect:/admin/login";
        var pageable = PageRequest.of(Math.max(0, page - 1), pageSize, Sort.by(Sort.Direction.DESC, "id"));
        var pageResult = userRepo.findAll(pageable);
        model.addAttribute("users", pageResult.getContent());
        model.addAttribute("total", pageResult.getTotalElements());
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("activeNav", "users");
        model.addAttribute("adminName", session.getAttribute("adminName"));
        return "admin/users";
    }
}
