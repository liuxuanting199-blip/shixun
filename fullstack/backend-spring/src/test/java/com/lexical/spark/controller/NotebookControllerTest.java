package com.lexical.spark.controller;

import com.lexical.spark.entity.UserWordCollection;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.UserWordCollectionRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.security.AuthPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotebookControllerTest {
    private final UserWordCollectionRepository collections = mock(UserWordCollectionRepository.class);
    private final VocabularyRepository vocabulary = mock(VocabularyRepository.class);
    private final NotebookController controller = new NotebookController(collections, vocabulary);

    @BeforeEach void login() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new AuthPrincipal(42L, "user"), null));
    }

    @AfterEach void cleanup() { SecurityContextHolder.clearContext(); }

    @Test void searchesOnlyCurrentUserAndBoundsPageSize() {
        when(collections.searchForUser(eq(42L), eq("reading"), eq("apple"), any(Pageable.class)))
                .thenReturn(Page.empty());
        var response = controller.list(1, 1000, " reading ", " apple ");
        assertEquals(0L, response.getData().get("total"));
        verify(collections).searchForUser(eq(42L), eq("reading"), eq("apple"),
                argThat(page -> page.getPageSize() == 100));
    }

    @Test void deletionAlwaysUsesCurrentUser() {
        controller.remove(9L);
        verify(collections).deleteByUserIdAndVocabularyId(42L, 9L);
    }

    @Test void cannotReviewAnotherUsersCollection() {
        when(collections.findByIdAndUserId(100L, 42L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class,
                () -> controller.submitReview(Map.of("collectionId", 100, "masteryLevel", 4)));
        verify(collections, never()).save(any());
    }

    @Test void addingToQueueDoesNotMarkWordReviewed() {
        UserWordCollection item = new UserWordCollection();
        item.setIsReviewed(0);
        when(collections.findByUserIdAndVocabularyId(42L, 9L)).thenReturn(Optional.of(item));
        controller.addToReviewQueue(9L);
        assertEquals(0, item.getIsReviewed());
        assertNotNull(item.getNextReviewAt());
        assertNull(item.getLastReviewedAt());
    }
}
