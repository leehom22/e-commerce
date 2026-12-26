package com.ecommerce.shopee.sales.shipment.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.sales.shipment.Shipment;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentRequest;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentResponse;

@Mapper (componentModel = "spring")
public interface ShipmentMapper {
    @Mapping (target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "shippedAt", ignore = true)
    @Mapping(target = "deliveredAt", ignore = true)
    Shipment toEntity(ShipmentRequest request);

    @Mapping(source = "order.id", target = "orderId")
    ShipmentResponse toResponse(Shipment entity);
}
