package com.ecommerce.shopee.database;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ecommerce.shopee.auth.dto.*;
import com.ecommerce.shopee.auth.service.AuthService;
import com.ecommerce.shopee.auth.exception.runtimeException.RefreshTokenReuseException;
import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.common.exception.*;
import com.ecommerce.shopee.engagement.review.dto.CreateReviewRequest;
import com.ecommerce.shopee.engagement.review.service.ReviewService;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.product.inventory.Inventory;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.sales.coupon.entity.*;
import com.ecommerce.shopee.sales.order.dto.*;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.service.OrderService;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.payment.dto.*;
import com.ecommerce.shopee.sales.payment.service.PaymentService;
import com.ecommerce.shopee.sales.payment.exception.InvalidPaymentTransitionException;
import com.ecommerce.shopee.sales.shipment.dto.*;
import com.ecommerce.shopee.sales.shipment.service.ShipmentService;
import com.ecommerce.shopee.shopping.cart.Cart;
import com.ecommerce.shopee.shopping.cartItem.CartItem;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.address.service.AddressService;
import com.ecommerce.shopee.user.dto.user.UpdateUserProfileRequest;
import com.ecommerce.shopee.user.service.UserService;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.ecommerce.shopee.support.MySqlIntegrationTestSupport;

import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;

@SpringBootTest(properties = {
        "spring.config.import=",
        "spring.flyway.enabled=true",
        "spring.flyway.baseline-on-migrate=false",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.open-in-view=false"
})
@org.testcontainers.junit.jupiter.Testcontainers(disabledWithoutDocker = false)
class MySqlWorkflowIntegrationTest extends MySqlIntegrationTestSupport {
    @Autowired private EntityManager em;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private AuthService auth;
    @Autowired private UserService users;
    @Autowired private AddressService addresses;
    @Autowired private OrderService orders;
    @Autowired private PaymentService payments;
    @Autowired private ShipmentService shipments;
    @Autowired private ReviewService reviews;
    @Autowired private Validator validator;

    @Test
    void migrationsRunOnMySqlAndJpaValidatesTheirSchema() {
        assertTrue(jdbc.queryForObject("SELECT VERSION()", String.class).startsWith("8.4"));
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = 0", Integer.class));
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '9' AND success = 1", Integer.class));
    }

    @Test
    void registrationLoginRotationAndReuseRevocationPersist() {
        String email = UUID.randomUUID() + "@example.com";
        RegisterRequest register = new RegisterRequest();
        register.setEmail(email);
        register.setPassword("Integration-password-123");
        register.setFirstName("Database");
        register.setLastName("Test");
        auth.register(register);
        LoginResponse login = auth.login(new LoginRequest(email, register.getPassword()));
        LoginResponse rotated = auth.refreshAccessToken(new RefreshTokenRequest(login.getRefreshToken()));
        assertNotEquals(login.getRefreshToken(), rotated.getRefreshToken());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM refresh_token WHERE token_hash = ? AND revoked_at IS NULL",
                Integer.class, RefreshToken.hashToken(rotated.getRefreshToken())));
        assertThrows(RefreshTokenReuseException.class,
                () -> auth.refreshAccessToken(new RefreshTokenRequest(login.getRefreshToken())));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM refresh_token WHERE user_id = ? AND revoked_at IS NULL",
                Integer.class, login.getUserId()));
    }

    @Test
    void profileUpdatesPersistAndAddressLookupChecksOwnership() {
        Fixture owner = fixture(2);
        Fixture stranger = fixture(2);
        UpdateUserProfileRequest update = new UpdateUserProfileRequest();
        update.setFirstName("Updated");
        users.updateUserProfile(update, owner.userId());
        assertEquals("Updated", users.getUserById(owner.userId()).getFirstName());
        assertNotNull(addresses.getAddressById(owner.userId(), owner.addressId()));
        assertThrows(ResourceNotFoundException.class,
                () -> addresses.getAddressById(stranger.userId(), owner.addressId()));
    }

    @Test
    void productVariantRelationshipsRoundTripAndSellerForeignKeyIsEnforced() {
        Fixture f = fixture(2);
        tx().executeWithoutResult(status -> {
            ProductVariant variant = em.find(ProductVariant.class, f.variantId());
            assertEquals(f.productId(), variant.getProduct().getId());
            assertEquals(f.userId(), variant.getProduct().getSeller().getId());
        });
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update("UPDATE products SET seller_id = ? WHERE id = ?", Long.MAX_VALUE, f.productId()));
    }

    @Test
    void duplicateCartVariantIsRejectedByMySql() {
        Fixture f = fixture(2);
        Long cartId = tx().execute(status -> {
            Cart cart = new Cart();
            cart.setUserAccount(em.getReference(UserAccount.class, f.userId()));
            em.persist(cart);
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setVariant(em.getReference(ProductVariant.class, f.variantId()));
            item.setQuantity(1);
            em.persist(item);
            return cart.getId();
        });
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("""
                INSERT INTO cart_item(cart_id, variant_id, quantity, created_at, updated_at)
                VALUES (?, ?, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, cartId, f.variantId()));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM cart_item WHERE cart_id = ?", Integer.class, cartId));
    }

    @Test
    void completeOrderPersistsItemsAndDeductsStock() {
        Fixture f = fixture(3);
        var order = orders.create(request(f, null), f.userId());
        var loaded = orders.getById(order.getId());
        assertEquals(f.userId(), loaded.getUserId());
        assertEquals(1, loaded.getItems().size());
        assertEquals(0, BigDecimal.TEN.compareTo(loaded.getTotalPrice()));
        assertEquals(2, stock(f));
    }

    @Test
    void databaseInsertFailureRollsBackEarlierStockDeduction() {
        Fixture f = fixture(3);
        jdbc.execute("CREATE TRIGGER reject_test_order BEFORE INSERT ON orders FOR EACH ROW "
                + "BEGIN IF NEW.user_id = " + f.userId()
                + " THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'injected-order-failure'; END IF; END");
        try {
            RuntimeException failure = assertThrows(RuntimeException.class,
                    () -> orders.create(request(f, null), f.userId()));
            Throwable cause = failure;
            while (cause.getCause() != null) cause = cause.getCause();
            assertTrue(cause.getMessage().contains("injected-order-failure"));
            assertEquals(3, stock(f));
            assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ?", Integer.class, f.userId()));
        } finally {
            jdbc.execute("DROP TRIGGER reject_test_order");
        }
    }

    @Test
    void concurrentOrdersForLastUnitAllowOneCommit() throws Exception {
        Fixture f = fixture(1);
        assertEquals(1, race(() -> {
            try {
                orders.create(request(f, null), f.userId());
                return 1;
            } catch (InsufficientStockException expected) {
                return 0;
            }
        }));
        assertEquals(0, stock(f));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ?", Integer.class, f.userId()));
    }

    @Test
    void concurrentCouponRedemptionCommitsOnlyOneOrder() throws Exception {
        Fixture f = fixture(3);
        Long couponId = tx().execute(status -> {
            Coupon coupon = Coupon.builder().code(UUID.randomUUID().toString())
                    .discountType(DiscountType.FIXED_AMOUNT).discountValue(BigDecimal.ONE)
                    .minOrderAmount(BigDecimal.ZERO).startDate(LocalDate.now().minusDays(1))
                    .endDate(LocalDate.now().plusDays(1)).usageLimit(1).usedCount(0).status(CouponStatus.ACTIVE).build();
            em.persist(coupon);
            return coupon.getId();
        });
        assertEquals(1, race(() -> {
            try {
                orders.create(request(f, couponId), f.userId());
                return 1;
            } catch (ResourceConflictException expected) {
                return 0;
            }
        }));
        assertEquals(1, jdbc.queryForObject("SELECT used_count FROM coupons WHERE id = ?", Integer.class, couponId));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM coupon_redemptions WHERE coupon_id = ?", Integer.class, couponId));
        assertEquals(2, stock(f));
    }

    @Test
    void duplicatePaymentIsRejectedAndFailedPaymentCancelsOrder() {
        Fixture f = fixture(3);
        Long orderId = orders.create(request(f, null), f.userId()).getId();
        PaymentRequest request = new PaymentRequest(orderId, PaymentMethod.CARD, UUID.randomUUID().toString(), BigDecimal.TEN);
        PaymentResponse payment = payments.create(request);
        assertThrows(DataIntegrityViolationException.class, () -> payments.create(request));
        payments.updateStatus(payment.id(), new PaymentStatusRequest(PaymentStatus.FAILED));
        assertEquals(PaymentStatus.FAILED, payments.getById(payment.id()).status());
        assertEquals(OrderStatus.CANCELLED, orders.getById(orderId).getStatus());
        assertEquals(3, stock(f));
        assertThrows(InvalidPaymentTransitionException.class,
                () -> payments.updateStatus(payment.id(), new PaymentStatusRequest(PaymentStatus.REFUNDED)));
    }

    @Test
    void shipmentLifecyclePersistsAndUpdatesOrderAfterCommit() {
        Fixture f = fixture(3);
        Long orderId = orders.create(request(f, null), f.userId()).getId();
        orders.updateStatus(orderId, new UpdateOrderStatusRequest(OrderStatus.CONFIRMED));
        var shipment = shipments.create(new ShipmentRequest(orderId, "Test carrier", UUID.randomUUID().toString()));
        shipments.updateStatus(shipment.id(), new ShipmentStatusRequest(ShipmentStatus.SHIPPED));
        shipments.updateStatus(shipment.id(), new ShipmentStatusRequest(ShipmentStatus.DELIVERED));
        var delivered = shipments.getById(shipment.id());
        assertNotNull(delivered.shippedAt());
        assertNotNull(delivered.deliveredAt());
        assertEquals(OrderStatus.DELIVERED, orders.getById(orderId).getStatus());
        assertThrows(ResourceConflictException.class,
                () -> shipments.updateStatus(shipment.id(), new ShipmentStatusRequest(ShipmentStatus.PENDING)));
        assertEquals(ShipmentStatus.DELIVERED, shipments.getById(shipment.id()).status());
    }

    @Test
    void reviewRatingsAreValidatedAndCurrentDuplicatePolicyAllowsMultipleReviews() {
        Fixture f = fixture(2);
        for (int invalid : new int[] {0, 6}) {
            assertFalse(validator.validate(new CreateReviewRequest(f.userId(), f.productId(), invalid, "Review")).isEmpty());
        }
        var valid = new CreateReviewRequest(f.userId(), f.productId(), 5, "Review");
        assertTrue(validator.validate(valid).isEmpty());
        var first = reviews.create(valid);
        var second = reviews.create(valid);
        assertNotEquals(first.id(), second.id());
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM reviews WHERE user_id = ? AND product_id = ?",
                Integer.class, f.userId(), f.productId()));
    }

    private int race(Callable<Integer> attempt) throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        Callable<Integer> worker = () -> {
            ready.countDown();
            if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("Start barrier timed out");
            return attempt.call();
        };
        try {
            var first = executor.submit(worker);
            var second = executor.submit(worker);
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();
            return first.get(30, TimeUnit.SECONDS) + second.get(30, TimeUnit.SECONDS);
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private TransactionTemplate tx() { return new TransactionTemplate(transactionManager); }

    private int stock(Fixture f) {
        return jdbc.queryForObject("SELECT stock_quantity FROM inventory WHERE variant_id = ?", Integer.class, f.variantId());
    }

    private CreateOrderRequest request(Fixture f, Long couponId) {
        OrderItemRequest item = new OrderItemRequest();
        item.setVariantId(f.variantId());
        item.setQuantity(1);
        return new CreateOrderRequest(f.userId(), f.addressId(), couponId, List.of(item));
    }

    private Fixture fixture(int stock) {
        return tx().execute(status -> {
            UserAccount user = new UserAccount();
            user.setEmail(UUID.randomUUID() + "@example.com");
            user.setPasswordHash("fixture-hash");
            user.setEnabled(true);
            user.setLocked(false);
            UserProfile profile = new UserProfile();
            profile.setFirstName("Database");
            profile.setLastName("Test");
            profile.setUserAccount(user);
            user.setUserProfile(profile);
            em.persist(user);
            Address address = new Address();
            address.setUserProfile(profile);
            address.setReceiverName("Database Test");
            address.setPhone("0123456789");
            address.setCountry("Malaysia");
            address.setState("Selangor");
            address.setCity("Test City");
            address.setPostcode("40000");
            address.setAddressLine1("Test Street");
            em.persist(address);
            Category category = new Category();
            category.setCategoryName("Database Test");
            category.setSlug(UUID.randomUUID().toString());
            em.persist(category);
            Product product = new Product();
            product.setCategory(category);
            product.setSeller(user);
            product.setName("Test product");
            product.setStatus("ACTIVE");
            em.persist(product);
            ProductVariant variant = new ProductVariant();
            variant.setProduct(product);
            variant.setSku(UUID.randomUUID().toString());
            variant.setPrice(BigDecimal.TEN);
            variant.setStatus("ACTIVE");
            em.persist(variant);
            Inventory inventory = new Inventory();
            inventory.setVariant(variant);
            inventory.setStockQuantity(stock);
            inventory.setReservedQuantity(0);
            em.persist(inventory);
            return new Fixture(user.getId(), address.getId(), product.getId(), variant.getId());
        });
    }

    private record Fixture(Long userId, Long addressId, Long productId, Long variantId) {}
}
