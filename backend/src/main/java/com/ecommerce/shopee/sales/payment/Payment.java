package com.ecommerce.shopee.sales.payment;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.payment.dto.PaymentMethod;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.payment.exception.InvalidPaymentTransitionException;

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

    @Version
    @Column(nullable = false)
    private Long version;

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

    public void transitionTo(PaymentStatus nextStatus) {
        if (nextStatus == null || !canTransitionTo(nextStatus)) {
            throw new InvalidPaymentTransitionException(
                    "Invalid payment status transition from " + status + " to " + nextStatus);
        }
        status = nextStatus;
        if (nextStatus == PaymentStatus.PAID && paidAt == null) {
            paidAt = LocalDateTime.now();
        }
    }

    private boolean canTransitionTo(PaymentStatus nextStatus) {
        return switch (status) {
            case PENDING -> nextStatus == PaymentStatus.PAID
                    || nextStatus == PaymentStatus.FAILED
                    || nextStatus == PaymentStatus.CANCELLED;
            case PAID -> nextStatus == PaymentStatus.REFUNDED;
            case FAILED, REFUNDED, CANCELLED -> false;
        };
    }

    @PrePersist
    void prePersist() {
        if (status == null) status = PaymentStatus.PENDING;
    }
}
