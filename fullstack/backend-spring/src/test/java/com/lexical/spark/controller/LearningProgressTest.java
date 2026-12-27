package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.UserLearningProgress;
import com.lexical.spark.repository.*;
import com.lexical.spark.security.AuthPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LearningProgressTest {
    private final ChapterRepository chapters = mock(ChapterRepository.class);
    private final UserLearningProgressRepository progress = mock(UserLearningProgressRepository.class);
    private final LearningActivityController controller = new LearningActivityController(chapters, progress,
            mock(UserStudyRecordRepository.class), mock(UserRepository.class), mock(UserProfileRepository.class));
    private final UsernamePasswordAuthenticationToken user =
            new UsernamePasswordAuthenticationToken(new AuthPrincipal(42L, "user"), null);

    private Chapter chapter(long id, int number) {
        Chapter c = new Chapter(); c.setId(id); c.setChapterNumber(number); return c;
    }

    @Test void newUserGetsZeroProgressAndFirstChapter() {
        when(chapters.findByStoryIdAndStatusOrderByOrderIndexAsc(5L, 2)).thenReturn(List.of(chapter(11, 1), chapter(12, 2)));
        when(progress.findByUserIdAndStoryId(42L, 5L)).thenReturn(List.of());
        var result = controller.progress(5L, user).getData();
        assertEquals(0, result.get("storyProgressPercentage"));
        assertEquals(1, result.get("chapterNumber"));
        assertEquals(false, result.get("hasProgress"));
        assertEquals(false, result.get("readingCompleted"));
        verify(progress).findByUserIdAndStoryId(42L, 5L);
    }

    @Test void progressUsesCurrentUsersPublishedChapters() {
        when(chapters.findByStoryIdAndStatusOrderByOrderIndexAsc(5L, 2)).thenReturn(List.of(chapter(11, 1), chapter(12, 2)));
        UserLearningProgress row = new UserLearningProgress();
        row.setChapterId(12L); row.setProgressPercentage(50); row.setReadingCompleted(1); row.setUpdatedAt(LocalDateTime.now());
        UserLearningProgress unpublished = new UserLearningProgress();
        unpublished.setChapterId(99L); unpublished.setProgressPercentage(100); unpublished.setUpdatedAt(LocalDateTime.now().plusDays(1));
        when(progress.findByUserIdAndStoryId(42L, 5L)).thenReturn(List.of(row, unpublished));
        var result = controller.progress(5L, user).getData();
        assertEquals(25, result.get("storyProgressPercentage"));
        assertEquals(2, result.get("chapterNumber"));
        assertEquals(true, result.get("readingCompleted"));
        assertEquals(false, result.get("listeningCompleted"));
    }
}
