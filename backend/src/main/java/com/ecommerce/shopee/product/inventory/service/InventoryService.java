package com.ecommerce.shopee.product.inventory.service;

import java.util.List;

import com.ecommerce.shopee.product.inventory.Inventory;
import com.ecommerce.shopee.product.inventory.dto.CreateInventoryRequest;
import com.ecommerce.shopee.product.inventory.dto.InventoryResponse;
import com.ecommerce.shopee.product.inventory.dto.UpdateInventoryRequest;

public interface InventoryService {
    InventoryResponse createInventory(CreateInventoryRequest inventory);

    List<InventoryResponse> getAllInventory();

    InventoryResponse getInventoryById(Long id);

    InventoryResponse getInventoryByVariantId(Long variantId);

    InventoryResponse updateInventory(Long id, UpdateInventoryRequest inventory);

    void deductStock(Long variantId, Integer quantity);

    void restoreStock(Long variantId, Integer quantity);

    void deleteInventory(Long id);
}
