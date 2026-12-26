package com.ecommerce.shopee.sales.order.component;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;

@Component
public class OrderPricingCalculator {
    public void calculate(Order order) {
        for (OrderItem item : order.getItems()) {
            item.setTotalPrice(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        order.setSubtotal(order.getItems().stream()
            .map(OrderItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
        order.setShippingFee(BigDecimal.ZERO);
        order.setTax(BigDecimal.ZERO);
        order.setTotalPrice(
            order.getSubtotal()
                .add(order.getShippingFee())
                .add(order.getTax())
        );

    }
}
