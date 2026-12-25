package com.ecommerce.shopee.sales.order.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.order.service.OrderServiceImpl;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.support.MySqlIntegrationTestSupport;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(OrderLifecycleEventListener.class)
class OrderLifecycleEventIntegrationTest extends MySqlIntegrationTestSupport {

    @Autowired private ApplicationEventPublisher eventPublisher;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private OrderRepository orderRepository;
    @Autowired private PlatformTransactionManager transactionManager;
    @MockitoBean private OrderServiceImpl orderService;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void paymentEventUpdatesOrderAfterCommitAndCanBeDeliveredAgain() {
        insertPendingOrder();
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        PaymentStatusChangedEvent event = new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID);

        transaction.executeWithoutResult(status -> {
            eventPublisher.publishEvent(event);
            assertEquals(OrderStatus.PENDING,
                    orderRepository.findById(1L).orElseThrow().getStatus());
        });
        assertEquals(OrderStatus.PAID, readOrderStatus());

        transaction.executeWithoutResult(status -> eventPublisher.publishEvent(event));
        assertEquals(OrderStatus.PAID, readOrderStatus());
    }

    private void insertPendingOrder() {
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update("""
                INSERT INTO user_account (id, email, password_hash, enabled, locked, created_at, updated_at)
                VALUES (1, 'event-test@example.com', 'password-hash', TRUE, FALSE, ?, ?)
                """, now, now);
        jdbcTemplate.update("""
                INSERT INTO user_profile (id, first_name, last_name, user_id)
                VALUES (1, 'Event', 'Test', 1)
                """);
        jdbcTemplate.update("""
                INSERT INTO user_address (id, receiver_name, phone, country, state, city, postcode,
                                          address_line1, default_address, created_at, updated_at, user_profile_id)
                VALUES (1, 'Event Test', '0123456789', 'Malaysia', 'Selangor', 'Shah Alam', '40000',
                        '1 Test Street', FALSE, ?, ?, 1)
                """, now, now);
        jdbcTemplate.update("""
                INSERT INTO orders (id, user_id, address_id, status, subtotal, shipping_fee, tax, total_price,
                                    receiver_name, phone, address_line1, city, postcode, created_at, updated_at)
                VALUES (1, 1, 1, 'PENDING', ?, ?, ?, ?, 'Event Test', '0123456789',
                        '1 Test Street', 'Shah Alam', '40000', ?, ?)
                """, new BigDecimal("10.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal("10.00"), now, now);
    }

    private OrderStatus readOrderStatus() {
        return orderRepository.findById(1L).orElseThrow().getStatus();
    }
}
