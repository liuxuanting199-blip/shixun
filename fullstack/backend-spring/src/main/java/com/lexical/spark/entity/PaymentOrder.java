package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payment_orders")
public class PaymentOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "order_no", nullable = false, unique = true, length = 64) private String orderNo;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "plan_code", nullable = false, length = 50) private String planCode;
    @Column(name = "amount_fen", nullable = false) private Integer amountFen;
    @Column(nullable = false, length = 20) private String status;
    @Column(nullable = false, length = 20) private String provider = "mock";
    @Column(name = "paid_at") private LocalDateTime paidAt;
    @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
}
