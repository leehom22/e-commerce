package com.ecommerce.shopee.sales.order.component;

import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce.shopee.product.inventory.service.InventoryService;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;
import java.util.List;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class OrderInventoryCoordinator {
    private final InventoryService inventoryService;

    public OrderInventoryCoordinator(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void deduct(List<OrderItemRequest> items) {
        Map<Long, Integer> quantitiesByVariant = new TreeMap<>();
        for (OrderItemRequest item : items) {
            quantitiesByVariant.merge(item.getVariantId(), item.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entry : quantitiesByVariant.entrySet()) {
            inventoryService.deductStock(entry.getKey(), entry.getValue());
        }
    }

    public void restore(Order order) {
        Map<Long, Integer> quantitiesByVariant = new TreeMap<>();
        for (OrderItem item : order.getItems()) {
            quantitiesByVariant.merge(item.getVariant().getId(), item.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entry : quantitiesByVariant.entrySet()) {
            inventoryService.restoreStock(entry.getKey(), entry.getValue());
        }
    }
}
