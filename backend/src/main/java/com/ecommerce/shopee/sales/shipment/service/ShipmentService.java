package com.ecommerce.shopee.sales.shipment.service;

import java.util.List;

import com.ecommerce.shopee.sales.shipment.dto.ShipmentRequest;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentResponse;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatusRequest;

public interface ShipmentService {
    ShipmentResponse create(ShipmentRequest request);
    ShipmentResponse getById(Long id);
    List<ShipmentResponse> getByOrder(Long orderId);
    ShipmentResponse updateStatus(Long id, ShipmentStatusRequest request);
}
