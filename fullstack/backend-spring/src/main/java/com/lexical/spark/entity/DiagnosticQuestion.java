package com.lexical.spark.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "diagnostic_questions")
public class DiagnosticQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "story_icon", length = 20)
    private String storyIcon;

    @Column(name = "story_title", length = 255)
    private String storyTitle;

    @Column(name = "passage_title", length = 255)
    private String passageTitle;

    @Column(name = "chapter_num", length = 10)
    private String chapterNum;

    @Column(columnDefinition = "TEXT")
    private String passage;

    @Column(columnDefinition = "TEXT")
    private String translation;

    @Column(columnDefinition = "TEXT")
    private String question;

    @Column(columnDefinition = "JSON")
    private String options;

    @Column(name = "correct_index")
    @JsonIgnore
    private Integer correctIndex;

    @Column(name = "`level`", length = 2)
    private String level;

    @Column(name = "`explain`", columnDefinition = "TEXT")
    @JsonIgnore
    private String explain;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
