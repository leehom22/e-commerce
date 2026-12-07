package com.ecommerce.shopee.product.inventory.service;

import com.ecommerce.shopee.common.exception.InsufficientStockException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.inventory.Inventory;
import com.ecommerce.shopee.product.inventory.InventoryRepository;
import com.ecommerce.shopee.product.inventory.dto.CreateInventoryRequest;
import com.ecommerce.shopee.product.inventory.dto.InventoryResponse;
import com.ecommerce.shopee.product.inventory.dto.UpdateInventoryRequest;
import com.ecommerce.shopee.product.inventory.mapper.InventoryMapper;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InventoryMapper inventoryMapper;

    public InventoryServiceImpl(
            InventoryRepository inventoryRepository,
            ProductVariantRepository productVariantRepository,
            InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.productVariantRepository = productVariantRepository;
        this.inventoryMapper = inventoryMapper;
    }

    @Override
    public InventoryResponse createInventory(CreateInventoryRequest request) {

        // Find the product variant
        ProductVariant variant = productVariantRepository
                .findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant not found with id: " + request.getVariantId()
                ));

        // Convert DTO -> Entity
        Inventory inventory = inventoryMapper.toEntity(request);

        // Set relationship
        inventory.setVariant(variant);

        // Save entity
        Inventory savedInventory = inventoryRepository.save(inventory);

        // Convert Entity -> Response DTO
        return inventoryMapper.toResponse(savedInventory);
    }


    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(inventoryMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id
                ));

        return inventoryMapper.toResponse(inventory);
    }


    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByVariantId(Long variantId) {

        Inventory inventory = inventoryRepository
                .findByVariant_Id(variantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for variant id: " + variantId
                ));

        return inventoryMapper.toResponse(inventory);
    }


    @Override
    public InventoryResponse updateInventory(
            Long id,
            UpdateInventoryRequest request
    ) {

        // Find existing inventory
        Inventory existing = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id
                ));

        // Find product variant
        ProductVariant variant = productVariantRepository
                .findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product variant not found with id: " + request.getVariantId()
                ));

        // Update existing entity using MapStruct
        inventoryMapper.updateEntity(request, existing);

        // Set relationship
        existing.setVariant(variant);

        // Save updated entity
        Inventory updatedInventory = inventoryRepository.save(existing);

        // Convert Entity -> Response DTO
        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    public void deductStock(Long variantId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Deduction quantity must be positive");
        }
        int updated = inventoryRepository.deductStock(variantId, quantity, LocalDateTime.now());
        if (updated == 0) {
            throw new InsufficientStockException("Insufficient stock for variant: " + variantId);
        }
    }

    @Override
    public void deleteInventory(Long id) {

        Inventory existing = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id
                ));

        inventoryRepository.delete(existing);
    }
}