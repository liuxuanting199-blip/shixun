package com.lexical.spark.repository;

import com.lexical.spark.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PaymentOrder> findByOrderNoAndUserId(String orderNo, Long userId);
    Optional<PaymentOrder> findTopByUserIdAndStatusOrderByPaidAtDesc(Long userId, String status);
    Page<PaymentOrder> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}
