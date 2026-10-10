package com.ecommerce.shopee.sales.payment;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.payment.dto.PaymentMethod;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;

@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_order_id", columnList = "order_id")
})
@Data  
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus status;

    @Column(nullable = false, unique = true, length = 150)
    private String transactionId;

    private LocalDateTime paidAt;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @PrePersist
    void prePersist() {
        if (status == null) status = PaymentStatus.PENDING;
    }
}
