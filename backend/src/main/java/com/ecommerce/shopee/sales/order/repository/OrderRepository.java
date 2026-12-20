package com.ecommerce.shopee.sales.order.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.variant WHERE o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"items", "items.variant", "address", "user", "coupon"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"address", "user", "coupon"})
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"address", "user", "coupon"})
    Page<Order> findByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"address", "user", "coupon"})
    Page<Order> findWithDetailsByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"address", "user", "coupon"})
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
