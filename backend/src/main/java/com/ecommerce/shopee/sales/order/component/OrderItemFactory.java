package com.ecommerce.shopee.sales.order.component;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.ProductImageRepository;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;
import com.ecommerce.shopee.sales.orderItem.mapper.OrderItemMapper;

@Component
public class OrderItemFactory {
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final OrderItemMapper orderItemMapper;

    public OrderItemFactory(ProductVariantRepository productVariantRepository,
            ProductImageRepository productImageRepository, OrderItemMapper orderItemMapper) {
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
        this.orderItemMapper = orderItemMapper;
    }

    public List<OrderItem> create(Order order, List<OrderItemRequest> requests) {
        // Batch pre-fetch variants (with products) and primary product images to avoid N+1 queries
        Set<Long> variantIds = requests.stream()
                .map(OrderItemRequest::getVariantId)
                .collect(Collectors.toSet());
        Map<Long, ProductVariant> variantMap = productVariantRepository.findWithProductByIdIn(variantIds)
                .stream()
                .collect(Collectors.toMap(ProductVariant::getId, Function.identity()));

        Set<Long> productIds = variantMap.values().stream()
                .map(variant -> variant.getProduct().getId())
                .collect(Collectors.toSet());
        Map<Long, String> primaryImageByProductId = new HashMap<>();
        if (!productIds.isEmpty()) {
            for (ProductImage image : productImageRepository.findByProduct_IdInOrderByProduct_IdAscDisplayOrderAsc(productIds)) {
                primaryImageByProductId.putIfAbsent(image.getProduct().getId(), image.getImageUrl());
            }
        }

        // Snapshot order items metadata
        List<OrderItem> items = requests.stream().map(
            itemRequest -> {
                OrderItem item = orderItemMapper.toEntity(itemRequest);
                item.setOrder(order);

                ProductVariant variant = variantMap.get(itemRequest.getVariantId());
                if (variant == null) {
                    throw new ResourceNotFoundException(
                        "Product variant not found: " + itemRequest.getVariantId()
                    );
                }
                item.setVariant(variant);
                item.setPrice(variant.getPrice());
                item.setDiscount(BigDecimal.ZERO);

                // Snapshot product & variant details
                item.setProductName(variant.getProduct().getName());
                item.setSku(variant.getSku());
                item.setSellerId(variant.getProduct().getSeller() != null
                        ? variant.getProduct().getSeller().getId()
                        : 0L);

                String variantDetails = "";
                if (variant.getColor() != null && !variant.getColor().isBlank()) {
                    variantDetails += variant.getColor();
                }
                if (variant.getSize() != null && !variant.getSize().isBlank()) {
                    variantDetails += (variantDetails.isEmpty() ? "" : ", ") + variant.getSize();
                }
                item.setVariantName(variantDetails.isEmpty() ? null : variantDetails);

                item.setImageUrl(primaryImageByProductId.get(variant.getProduct().getId()));

                return item;
            }
        ).toList();

        return new ArrayList<>(items);
    }
}
