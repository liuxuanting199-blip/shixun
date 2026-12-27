package com.lexical.spark.repository;

import com.lexical.spark.entity.DiagnosticQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticQuestionRepository extends JpaRepository<DiagnosticQuestion, Long> {
    List<DiagnosticQuestion> findAllByOrderBySortOrderAsc();
}