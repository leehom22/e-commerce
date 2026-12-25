package com.ecommerce.shopee.product.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.product.category.CategoryRepository;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.support.MySqlIntegrationTestSupport;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class InventoryConcurrencyIntegrationTest extends MySqlIntegrationTestSupport {

    @Autowired private InventoryRepository inventoryRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ProductVariantRepository productVariantRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    @Test
    void concurrentPurchasesOfLastAvailableUnitAllowExactlyOneDeduction() throws Exception {
        Long variantId = createVariantWithStock(1, 0);
        TransactionTemplate transactions = new TransactionTemplate(transactionManager);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> attemptDeduction(transactions, variantId, ready, start));
            var second = executor.submit(() -> attemptDeduction(transactions, variantId, ready, start));
            ready.await(10, TimeUnit.SECONDS);
            start.countDown();

            assertEquals(1, first.get(20, TimeUnit.SECONDS) + second.get(20, TimeUnit.SECONDS));
        }

        Integer remainingStock = transactions.execute(status -> inventoryRepository.findByVariant_Id(variantId)
                .orElseThrow().getStockQuantity());
        assertEquals(0, remainingStock);
    }

    @Test
    void stockDeductionRollsBackWhenOrderPersistenceFails() {
        Long variantId = createVariantWithStock(3, 0);
        TransactionTemplate transactions = new TransactionTemplate(transactionManager);

        assertThrows(IllegalStateException.class, () -> transactions.execute(status -> {
            int updated = inventoryRepository.deductStock(variantId, 2, java.time.LocalDateTime.now());
            assertEquals(1, updated);
            throw new IllegalStateException("Simulated order persistence failure");
        }));

        Integer remainingStock = transactions.execute(status -> inventoryRepository.findByVariant_Id(variantId)
                .orElseThrow().getStockQuantity());
        assertEquals(3, remainingStock);
    }

    private int attemptDeduction(
            TransactionTemplate transactions,
            Long variantId,
            CountDownLatch ready,
            CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timed out waiting to start concurrent deduction");
        }
        return transactions.execute(status -> inventoryRepository.deductStock(
                variantId, 1, java.time.LocalDateTime.now()));
    }

    private Long createVariantWithStock(int stock, int reserved) {
        TransactionTemplate transactions = new TransactionTemplate(transactionManager);
        return transactions.execute(status -> {
            Category category = new Category();
            category.setCategoryName("Integration category");
            category.setSlug("integration-category");
            category = categoryRepository.save(category);

            Product product = new Product();
            product.setCategory(category);
            product.setName("Integration product");
            product.setStatus("ACTIVE");
            product = productRepository.save(product);

            ProductVariant variant = new ProductVariant();
            variant.setProduct(product);
            variant.setSku("IT-" + System.nanoTime());
            variant.setPrice(new BigDecimal("10.00"));
            variant.setStatus("ACTIVE");
            variant = productVariantRepository.save(variant);

            Inventory inventory = new Inventory();
            inventory.setVariant(variant);
            inventory.setStockQuantity(stock);
            inventory.setReservedQuantity(reserved);
            inventoryRepository.save(inventory);
            return variant.getId();
        });
    }
}
