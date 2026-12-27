package com.lexical.spark.repository;

import com.lexical.spark.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
    List<UserStory> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<UserStory> findByStatusOrderBySubmittedAtAsc(String status);
    Optional<UserStory> findByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select story from UserStory story where story.id = :id and story.userId = :userId")
    Optional<UserStory> findOwnedForUpdate(@Param("id") Long id, @Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select story from UserStory story where story.id = :id")
    Optional<UserStory> findByIdForUpdate(@Param("id") Long id);
}
