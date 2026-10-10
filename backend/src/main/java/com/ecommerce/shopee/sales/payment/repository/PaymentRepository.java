package com.ecommerce.shopee.sales.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.sales.payment.Payment;

public interface PaymentRepository extends JpaRepository<Payment,Long>{
    List<Payment> findByOrderId(Long orderId);
}
