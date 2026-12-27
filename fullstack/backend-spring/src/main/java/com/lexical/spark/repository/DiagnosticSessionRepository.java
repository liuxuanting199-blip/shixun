package com.lexical.spark.repository;
import com.lexical.spark.entity.DiagnosticSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface DiagnosticSessionRepository extends JpaRepository<DiagnosticSession, Long> {
    Optional<DiagnosticSession> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserId(Long userId);
}
