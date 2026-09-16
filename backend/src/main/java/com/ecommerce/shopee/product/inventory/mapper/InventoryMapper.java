package com.ecommerce.shopee.product.inventory.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.product.inventory.Inventory;
import com.ecommerce.shopee.product.inventory.dto.CreateInventoryRequest;
import com.ecommerce.shopee.product.inventory.dto.InventoryResponse;
import com.ecommerce.shopee.product.inventory.dto.UpdateInventoryRequest;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Inventory toEntity(CreateInventoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateInventoryRequest request,
            @MappingTarget Inventory inventory
    );

    @Mapping(
            target = "variantId",
            source = "variant.id"
    )
    InventoryResponse toResponse(Inventory inventory);
}
