package com.lexical.spark.service;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.HexFormat;

@Service
public class ContentImportService {
    private static final long MAX_TXT_BYTES = 2L * 1024 * 1024;

    private final StoryRepository storyRepository;
    private final ChapterRepository chapterRepository;
    private final JdbcTemplate jdbcTemplate;

    public ContentImportService(StoryRepository storyRepository,
                                ChapterRepository chapterRepository,
                                JdbcTemplate jdbcTemplate) {
        this.storyRepository = storyRepository;
        this.chapterRepository = chapterRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public ImportResult importTxt(Long storyId, String chapterTitle, String chapterTitleCn,
                                  String sourceTitle, String author, String licenseCode,
                                  String evidenceUrl, boolean commercialUse,
                                  boolean derivativeUse, boolean aiProcessingAllowed,
                                  boolean rightsConfirmed, MultipartFile file) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> BusinessException.notFound("故事不存在"));
        if (!rightsConfirmed) throw BusinessException.badRequest("必须确认拥有导入和处理该内容的合法权利");
        if (licenseCode == null || licenseCode.isBlank()) throw BusinessException.badRequest("许可证代码不能为空");
        if (!aiProcessingAllowed) throw BusinessException.badRequest("用于 RAG 的内容必须明确允许 AI 处理");
        if (file == null || file.isEmpty()) throw BusinessException.badRequest("TXT 文件不能为空");
        if (file.getSize() > MAX_TXT_BYTES) throw BusinessException.badRequest("TXT 文件不能超过 2MB");
        String originalName = file.getOriginalFilename() == null ? "content.txt" : file.getOriginalFilename();
        if (!originalName.toLowerCase().endsWith(".txt")) throw BusinessException.badRequest("仅支持 .txt 文件");

        String text = decodeUtf8(file).replace("\u0000", "").replace("\r\n", "\n").strip();
        if (text.length() < 100) throw BusinessException.badRequest("正文过短，至少需要 100 个字符");
        long englishLetters = text.chars().filter(c -> (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')).count();
        if (englishLetters < text.length() / 3L) throw BusinessException.badRequest("未检测到足够的英文学习内容");

        int chapterNumber = (int) chapterRepository.countByStoryId(storyId) + 1;
        Chapter chapter = new Chapter();
        chapter.setStoryId(storyId);
        chapter.setChapterNumber(chapterNumber);
        chapter.setOrderIndex(chapterNumber);
        chapter.setTitle(requiredText(chapterTitle, "章节标题", 255));
        chapter.setTitleCn(optionalText(chapterTitleCn, "中文章节标题", 255));
        chapter.setReadingContentEn(text);
        chapter.setEstimatedMinutes(Math.max(5, Math.min(180, text.split("\\s+").length / 180)));
        chapter.setStatus(0);
        Chapter saved = chapterRepository.save(chapter);

        story.setTotalChapters((int) chapterRepository.countByStoryId(storyId));
        storyRepository.save(story);

        String normalizedSourceTitle = optionalText(sourceTitle, "来源标题", 255);
        long sourceId = insertSource(normalizedSourceTitle == null
                        ? requiredText(originalName, "文件名", 255) : normalizedSourceTitle,
                optionalText(author, "作者", 255), requiredText(licenseCode, "许可证代码", 100),
                optionalText(evidenceUrl, "授权证明地址", 500), commercialUse, derivativeUse, aiProcessingAllowed);
        String hash = sha256(text);
        jdbcTemplate.update("""
                INSERT INTO content_versions
                    (source_id, story_id, chapter_id, version_no, content_hash, parser_version, index_status)
                VALUES (?, ?, ?, ?, ?, 'txt-import-v1', 'pending')
                """, sourceId, storyId, saved.getId(), "1", hash);

        return new ImportResult(storyId, saved.getId(), sourceId, hash, text.length(), chapterNumber, "draft");
    }

    @Transactional
    public void recordRevisionAndValidateRights(Chapter chapter, boolean rightsConfirmed) {
        List<Long> sourceIds = jdbcTemplate.queryForList("""
                SELECT source_id FROM content_versions
                WHERE chapter_id = ? ORDER BY id DESC LIMIT 1
                """, Long.class, chapter.getId());
        Long sourceId;
        if (sourceIds.isEmpty()) {
            if (!rightsConfirmed) {
                throw BusinessException.badRequest("首次保存正文前必须确认内容为原创或已获得合法授权");
            }
            sourceId = insertSource("管理员原创章节 #" + chapter.getId(), null,
                    "internal-proprietary", null, true, true, true);
        } else {
            sourceId = sourceIds.get(0);
        }
        Integer approved = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM content_sources
                WHERE id = ? AND review_status = 'approved' AND ai_processing_allowed = 1
                  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                """, Integer.class, sourceId);
        if (approved == null || approved == 0) {
            throw BusinessException.badRequest("内容授权未通过或已过期，不能保存发布版本");
        }
        String text = chapter.getReadingContentEn() == null ? "" : chapter.getReadingContentEn().strip();
        if (text.isEmpty()) throw BusinessException.badRequest("英文正文不能为空");
        String contentHash = sha256(text);
        java.sql.Timestamp publishedAt = chapter.getStatus() == 2 ? java.sql.Timestamp.from(Instant.now()) : null;
        jdbcTemplate.update("""
                INSERT IGNORE INTO content_versions
                    (source_id, story_id, chapter_id, version_no, content_hash, parser_version, index_status,
                     published_at)
                VALUES (?, ?, ?, ?, ?, 'editor-v1', 'pending', ?)
                """, sourceId, chapter.getStoryId(), chapter.getId(), Instant.now().toString(), contentHash,
                publishedAt);
        // 同一正文从草稿切换为发布时，唯一键会使 INSERT IGNORE 跳过；此处补齐发布状态和索引状态。
        if (publishedAt != null) {
            jdbcTemplate.update("""
                    UPDATE content_versions
                    SET published_at = COALESCE(published_at, ?), index_status = 'pending'
                    WHERE source_id = ? AND content_hash = ?
                    """, publishedAt, sourceId, contentHash);
        }
    }

    public void assertStoryPublishable(Long storyId) {
        Integer published = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chapters WHERE story_id = ? AND status = 2",
                Integer.class, storyId);
        if (published == null || published == 0) {
            throw BusinessException.badRequest("故事至少需要一个已发布章节");
        }
        Integer invalid = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM chapters c
                WHERE c.story_id = ? AND c.status = 2
                  AND NOT EXISTS (
                    SELECT 1 FROM content_versions cv
                    JOIN content_sources cs ON cs.id = cv.source_id
                    WHERE cv.chapter_id = c.id
                      AND cs.review_status = 'approved'
                      AND cs.ai_processing_allowed = 1
                      AND (cs.expires_at IS NULL OR cs.expires_at > CURRENT_TIMESTAMP)
                  )
                """, Integer.class, storyId);
        if (invalid != null && invalid > 0) {
            throw BusinessException.badRequest("存在未完成授权校验的已发布章节");
        }
    }

    private long insertSource(String title, String author, String licenseCode, String evidenceUrl,
                              boolean commercialUse, boolean derivativeUse, boolean aiProcessingAllowed) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO content_sources
                        (source_type, title, author, license_code, license_evidence_url,
                         commercial_use, derivative_use, ai_processing_allowed, review_status)
                    VALUES ('txt-upload', ?, ?, ?, ?, ?, ?, ?, 'approved')
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, title);
            statement.setString(2, blankToNull(author));
            statement.setString(3, licenseCode.strip());
            statement.setString(4, blankToNull(evidenceUrl));
            statement.setBoolean(5, commercialUse);
            statement.setBoolean(6, derivativeUse);
            statement.setBoolean(7, aiProcessingAllowed);
            return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new IllegalStateException("Content source key was not generated");
        return key.longValue();
    }

    private String decodeUtf8(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException exception) {
            throw BusinessException.badRequest("TXT 必须使用 UTF-8 编码");
        } catch (Exception exception) {
            throw BusinessException.badRequest("TXT 文件读取失败");
        }
    }

    private String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String requiredText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) throw BusinessException.badRequest(label + "不能为空");
        String normalized = value.strip();
        if (normalized.length() > maxLength) throw BusinessException.badRequest(label + "不能超过 " + maxLength + " 个字符");
        return normalized;
    }

    private String optionalText(String value, String label, int maxLength) {
        String normalized = blankToNull(value);
        if (normalized != null && normalized.length() > maxLength) {
            throw BusinessException.badRequest(label + "不能超过 " + maxLength + " 个字符");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    public record ImportResult(Long storyId, Long chapterId, Long sourceId, String contentHash,
                               int characters, int chapterNumber, String status) {}
}
