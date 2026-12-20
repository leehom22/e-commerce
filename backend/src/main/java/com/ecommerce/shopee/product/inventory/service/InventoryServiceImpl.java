package com.ecommerce.shopee.product.inventory.service;

import com.ecommerce.shopee.common.exception.InsufficientStockException;
import com.ecommerce.shopee.common.exception.ResourceConflictException;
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

        if (!existing.getVariant().getId().equals(request.getVariantId())) {
            throw new ResourceConflictException("Inventory cannot be reassigned to another product variant");
        }
        if (request.getStockQuantity() == null || request.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity must be zero or greater");
        }
        if (request.getReservedQuantity() == null || request.getReservedQuantity() < 0) {
            throw new IllegalArgumentException("Reserved quantity must be zero or greater");
        }
        if (request.getReservedQuantity() > request.getStockQuantity()) {
            throw new ResourceConflictException("Reserved quantity cannot exceed stock quantity");
        }

        // General inventory edits may set quantities, but must preserve inventory invariants.
        inventoryMapper.updateEntity(request, existing);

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
    public void restoreStock(Long variantId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Restoration quantity must be positive");
        }
        int updated = inventoryRepository.restoreStock(variantId, quantity, LocalDateTime.now());
        if (updated == 0) {
            throw new ResourceNotFoundException("Inventory not found for variant: " + variantId);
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
