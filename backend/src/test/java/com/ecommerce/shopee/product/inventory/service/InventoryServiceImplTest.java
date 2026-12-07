package com.ecommerce.shopee.product.inventory.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.InsufficientStockException;
import com.ecommerce.shopee.product.inventory.InventoryRepository;
import com.ecommerce.shopee.product.inventory.mapper.InventoryMapper;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;

class InventoryServiceImplTest {

    private InventoryRepository inventoryRepository;
    private InventoryServiceImpl service;

    @BeforeEach
    void setUp() {
        inventoryRepository = mock(InventoryRepository.class);
        service = new InventoryServiceImpl(
                inventoryRepository,
                mock(ProductVariantRepository.class),
                mock(InventoryMapper.class));
    }

    @Test
    void deductStockSucceedsWhenRowsUpdated() {
        when(inventoryRepository.deductStock(eq(10L), eq(3), any(LocalDateTime.class)))
                .thenReturn(1);

        service.deductStock(10L, 3);

        verify(inventoryRepository).deductStock(eq(10L), eq(3), any(LocalDateTime.class));
    }

    @Test
    void deductStockThrowsInsufficientStockWhenNoRowsUpdated() {
        when(inventoryRepository.deductStock(eq(10L), eq(5), any(LocalDateTime.class)))
                .thenReturn(0);

        assertThrows(InsufficientStockException.class, () -> service.deductStock(10L, 5));
    }

    @Test
    void deductStockRejectsNonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> service.deductStock(10L, 0));
        assertThrows(IllegalArgumentException.class, () -> service.deductStock(10L, -1));
        assertThrows(IllegalArgumentException.class, () -> service.deductStock(10L, null));

        verify(inventoryRepository, never()).deductStock(any(), any(), any());
    }
}
