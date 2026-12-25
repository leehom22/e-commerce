package com.ecommerce.shopee.sales.order.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.ProductImageRepository;
import com.ecommerce.shopee.product.inventory.service.InventoryService;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.sales.coupon.entity.Coupon;
import com.ecommerce.shopee.sales.coupon.entity.CouponRedemption;
import com.ecommerce.shopee.sales.coupon.repository.CouponRedemptionRepository;
import com.ecommerce.shopee.sales.coupon.repository.CouponRepository;
import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.mapper.OrderMapper;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;
import com.ecommerce.shopee.sales.orderItem.mapper.OrderItemMapper;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.address.AddressRepository;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service 
@Transactional 
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final UserAccountRepository userAccountRepository;
    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final InventoryService inventoryService;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            UserAccountRepository userAccountRepository,
            CouponRepository couponRepository,
            CouponRedemptionRepository couponRedemptionRepository,
            OrderMapper orderMapper,
            OrderItemMapper orderItemMapper,
            ProductVariantRepository productVariantRepository,
            ProductImageRepository productImageRepository,
            InventoryService inventoryService) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.userAccountRepository = userAccountRepository;
        this.couponRepository = couponRepository;
        this.couponRedemptionRepository = couponRedemptionRepository;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
        this.inventoryService = inventoryService;
    }

    @Override 
    public OrderResponse create(CreateOrderRequest request, Long authenticatedUserId) {
        Order order = orderMapper.toEntity(request);

        // Use the authenticated identity; the userId in the request is untrusted.
        UserAccount user = userAccountRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + authenticatedUserId));
        order.setUser(user);

        // Only allow shipping to an address owned by the authenticated user.
        Address address = addressRepository.findByIdAndUserProfile_UserAccount_Id(request.addressId(), authenticatedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + request.addressId()));
        order.setAddress(address);
        order.setReceiverName(address.getReceiverName());
        order.setPhone(address.getPhone());
        order.setAddressLine1(address.getAddressLine1());
        order.setAddressLine2(address.getAddressLine2());
        order.setCity(address.getCity());
        order.setPostcode(address.getPostcode());

        // Batch pre-fetch variants (with products) and primary product images to avoid N+1 queries
        Set<Long> variantIds = request.items().stream()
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
        List<OrderItem> items = request.items().stream().map(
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

                item.setTotalPrice(
                    variant.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                );
                return item;
            }
        ).toList();

        order.setItems(new ArrayList<>(items));
        order.setSubtotal(items.stream()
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

        // Optional Coupon handling & redemption validation
        Coupon coupon = null;
        if (request.couponId() != null) {
            coupon = couponRepository.findByIdForUpdate(request.couponId())
                    .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + request.couponId()));

            if (couponRedemptionRepository.existsByCoupon_IdAndUser_Id(coupon.getId(), user.getId())) {
                throw new ResourceConflictException("User has already redeemed coupon: " + coupon.getCode());
            }

            coupon.validateApplicable(order.getSubtotal(), LocalDate.now());
            coupon.incrementUsage();
            order.setCoupon(coupon);
        }

        // Atomically deduct stock in deterministic variantId order to prevent deadlocks
        Map<Long, Integer> quantitiesByVariant = new TreeMap<>();
        for (OrderItemRequest itemRequest : request.items()) {
            quantitiesByVariant.merge(itemRequest.getVariantId(), itemRequest.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entry : quantitiesByVariant.entrySet()) {
            inventoryService.deductStock(entry.getKey(), entry.getValue());
        }

        Order savedOrder = orderRepository.save(order);

        // Record coupon redemption if coupon was applied
        if (coupon != null) {
            couponRepository.save(coupon);

            CouponRedemption redemption = CouponRedemption.builder()
                    .coupon(coupon)
                    .user(user)
                    .order(savedOrder)
                    .redeemedAt(LocalDateTime.now())
                    .build();
            couponRedemptionRepository.save(redemption);
        }
        
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return orderRepository.findWithDetailsById(id)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getByUser(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable)
                .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAll(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable)
                .map(orderMapper::toResponse);
    }

    @Override
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        OrderStatus previousStatus = order.getStatus();
        order.transitionTo(request.status());
        if (previousStatus == OrderStatus.PENDING && request.status() == OrderStatus.CANCELLED) {
            restoreOrderStock(order);
        }
        return orderMapper.toResponse(orderRepository.save(order));
    }

    public void cancelPendingOrderAfterPaymentFailure(Long orderId) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }
        order.transitionTo(OrderStatus.CANCELLED);
        restoreOrderStock(order);
        orderRepository.save(order);
    }

    private void restoreOrderStock(Order order) {
        Map<Long, Integer> quantitiesByVariant = new TreeMap<>();
        for (OrderItem item : order.getItems()) {
            quantitiesByVariant.merge(item.getVariant().getId(), item.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> entry : quantitiesByVariant.entrySet()) {
            inventoryService.restoreStock(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }

}
