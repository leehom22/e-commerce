package com.ecommerce.shopee.sales.order.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.ecommerce.shopee.common.exception.InsufficientStockException;
import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.ProductImageRepository;
import com.ecommerce.shopee.product.inventory.service.InventoryService;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.sales.coupon.entity.Coupon;
import com.ecommerce.shopee.sales.coupon.entity.CouponRedemption;
import com.ecommerce.shopee.sales.coupon.entity.CouponStatus;
import com.ecommerce.shopee.sales.coupon.entity.DiscountType;
import com.ecommerce.shopee.sales.coupon.repository.CouponRedemptionRepository;
import com.ecommerce.shopee.sales.coupon.repository.CouponRepository;
import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.mapper.OrderMapper;
import com.ecommerce.shopee.sales.order.component.OrderItemFactory;
import com.ecommerce.shopee.sales.order.component.OrderPricingCalculator;
import com.ecommerce.shopee.sales.order.component.OrderInventoryCoordinator;
import com.ecommerce.shopee.sales.order.component.OrderCouponCoordinator;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;
import com.ecommerce.shopee.sales.orderItem.mapper.OrderItemMapper;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.address.AddressRepository;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

class OrderServiceImplTest {

    private OrderRepository orderRepository;
    private AddressRepository addressRepository;
    private UserAccountRepository userAccountRepository;
    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private ProductVariantRepository productVariantRepository;
    private ProductImageRepository productImageRepository;
    private InventoryService inventoryService;
    private CouponRepository couponRepository;
    private CouponRedemptionRepository couponRedemptionRepository;
    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        addressRepository = mock(AddressRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        productVariantRepository = mock(ProductVariantRepository.class);
        productImageRepository = mock(ProductImageRepository.class);
        inventoryService = mock(InventoryService.class);
        couponRepository = mock(CouponRepository.class);
        couponRedemptionRepository = mock(CouponRedemptionRepository.class);

        service = new OrderServiceImpl(
                orderRepository,
                addressRepository,
                userAccountRepository,
                orderMapper,
                new OrderItemFactory(productVariantRepository, productImageRepository, orderItemMapper),
                new OrderPricingCalculator(),
                new OrderInventoryCoordinator(inventoryService),
                new OrderCouponCoordinator(couponRepository, couponRedemptionRepository));
    }

    @Test
    void createDeductsAggregatedStockInSortedVariantOrderBeforeSaving() {
        CreateOrderRequest request = buildRequest(
                itemRequest(20L, 2),
                itemRequest(10L, 1),
                itemRequest(20L, 3));
        stubOrderDependencies(10L, 20L);
        OrderResponse expected = new OrderResponse();
        when(orderMapper.toResponse(any(Order.class))).thenReturn(expected);

        OrderResponse actual = service.create(request, 1L);

        assertEquals(expected, actual);
        InOrder inOrder = inOrder(inventoryService, orderRepository);
        inOrder.verify(inventoryService).deductStock(10L, 1);
        inOrder.verify(inventoryService).deductStock(20L, 5);
        inOrder.verify(orderRepository).save(any(Order.class));
        verify(productVariantRepository).findWithProductByIdIn(anyCollection());
        verify(productVariantRepository, never()).findById(any());
        verify(productImageRepository).findByProduct_IdInOrderByProduct_IdAscDisplayOrderAsc(anyCollection());
        verify(productImageRepository, never()).findByProduct_IdOrderByDisplayOrderAsc(any());
    }

    @Test
    void createThrowsResourceNotFoundWhenVariantMissingInBatch() {
        CreateOrderRequest request = buildRequest(itemRequest(10L, 1), itemRequest(99L, 1));
        stubOrderDependencies(10L);

        assertThrows(ResourceNotFoundException.class, () -> service.create(request, 1L));

        verify(inventoryService, never()).deductStock(any(), any());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createThrowsInsufficientStockAndDoesNotSaveOrder() {
        CreateOrderRequest request = buildRequest(itemRequest(10L, 4));
        stubOrderDependencies(10L);
        doThrow(new InsufficientStockException("Insufficient stock for variant: 10"))
                .when(inventoryService).deductStock(10L, 4);

        assertThrows(InsufficientStockException.class, () -> service.create(request, 1L));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createAppliesValidCouponWithPessimisticLockAndRecordsRedemption() {
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                2L,
                55L,
                List.of(itemRequest(10L, 2)));
        stubOrderDependencies(10L);

        LocalDate today = LocalDate.now();
        Coupon coupon = Coupon.builder()
                .id(55L)
                .code("SAVE10")
                .discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("10.00"))
                .minOrderAmount(new BigDecimal("50.00"))
                .startDate(today.minusDays(1))
                .endDate(today.plusDays(1))
                .usageLimit(10)
                .usedCount(3)
                .status(CouponStatus.ACTIVE)
                .build();
        when(couponRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(coupon));
        when(couponRedemptionRepository.existsByCoupon_IdAndUser_Id(55L, 1L)).thenReturn(false);
        OrderResponse expected = new OrderResponse();
        when(orderMapper.toResponse(any(Order.class))).thenReturn(expected);

        OrderResponse actual = service.create(request, 1L);

        assertEquals(expected, actual);
        assertEquals(4, coupon.getUsedCount());
        verify(couponRepository).findByIdForUpdate(55L);
        verify(couponRepository).save(coupon);
        verify(couponRedemptionRepository).save(any(CouponRedemption.class));
    }

    @Test
    void createRejectsCouponWhenSubtotalBelowMinOrderAmount() {
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                2L,
                55L,
                List.of(itemRequest(10L, 1)));
        stubOrderDependencies(10L);

        LocalDate today = LocalDate.now();
        Coupon coupon = Coupon.builder()
                .id(55L)
                .code("SAVE10")
                .discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("10.00"))
                .minOrderAmount(new BigDecimal("50.00"))
                .startDate(today.minusDays(1))
                .endDate(today.plusDays(1))
                .usageLimit(10)
                .usedCount(3)
                .status(CouponStatus.ACTIVE)
                .build();
        when(couponRepository.findByIdForUpdate(55L)).thenReturn(Optional.of(coupon));
        when(couponRedemptionRepository.existsByCoupon_IdAndUser_Id(55L, 1L)).thenReturn(false);

        assertThrows(ResourceConflictException.class, () -> service.create(request, 1L));

        assertEquals(3, coupon.getUsedCount());
        verify(inventoryService, never()).deductStock(any(), any());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateStatusRejectsInvalidTransitionFromCancelledToDelivered() {
        Order cancelledOrder = Order.builder().id(1L).status(OrderStatus.CANCELLED).build();
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cancelledOrder));

        assertThrows(ResourceConflictException.class,
                () -> service.updateStatus(1L, new UpdateOrderStatusRequest(OrderStatus.DELIVERED)));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancellingPendingOrderRestoresAggregatedStock() {
        Order pendingOrder = orderWithItems(OrderStatus.PENDING, 2, 3);
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(pendingOrder));
        when(orderMapper.toResponse(any(Order.class))).thenReturn(new OrderResponse());

        service.updateStatus(1L, new UpdateOrderStatusRequest(OrderStatus.CANCELLED));

        verify(inventoryService).restoreStock(10L, 5);
        assertEquals(OrderStatus.CANCELLED, pendingOrder.getStatus());
    }

    @Test
    void paymentFailureRestoresStockOnlyWhileOrderIsPending() {
        Order pendingOrder = orderWithItems(OrderStatus.PENDING, 2, 3);
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(pendingOrder));

        service.cancelPendingOrderAfterPaymentFailure(1L);
        service.cancelPendingOrderAfterPaymentFailure(1L);

        verify(inventoryService).restoreStock(10L, 5);
        assertEquals(OrderStatus.CANCELLED, pendingOrder.getStatus());
    }

    private Order orderWithItems(OrderStatus status, int quantity1, int quantity2) {
        ProductVariant variant = new ProductVariant();
        variant.setId(10L);
        OrderItem first = new OrderItem();
        first.setVariant(variant);
        first.setQuantity(quantity1);
        OrderItem second = new OrderItem();
        second.setVariant(variant);
        second.setQuantity(quantity2);
        return Order.builder().id(1L).status(status).items(List.of(first, second)).build();
    }

    private CreateOrderRequest buildRequest(OrderItemRequest... items) {
        return new CreateOrderRequest(
                1L,
                2L,
                null,
                List.of(items));
    }

    private OrderItemRequest itemRequest(Long variantId, int quantity) {
        OrderItemRequest item = new OrderItemRequest();
        item.setVariantId(variantId);
        item.setQuantity(quantity);
        return item;
    }

    private void stubOrderDependencies(Long... variantIds) {
        Order mappedOrder = new Order();
        mappedOrder.setShippingFee(new BigDecimal("5.00"));
        mappedOrder.setTax(new BigDecimal("1.00"));
        when(orderMapper.toEntity(any(CreateOrderRequest.class))).thenReturn(mappedOrder);

        UserAccount user = new UserAccount();
        user.setId(1L);
        when(userAccountRepository.findById(1L)).thenReturn(Optional.of(user));

        Address address = new Address();
        address.setId(2L);
        address.setReceiverName("Alice");
        address.setPhone("1234567890");
        address.setAddressLine1("123 Main St");
        address.setCity("KL");
        address.setPostcode("50000");
        when(addressRepository.findByIdAndUserProfile_UserAccount_Id(2L, 1L)).thenReturn(Optional.of(address));

        when(orderItemMapper.toEntity(any(OrderItemRequest.class))).thenAnswer(inv -> {
            OrderItemRequest req = inv.getArgument(0);
            OrderItem item = new OrderItem();
            item.setQuantity(req.getQuantity());
            return item;
        });

        List<ProductVariant> variants = new ArrayList<>();
        List<ProductImage> images = new ArrayList<>();
        for (Long variantId : variantIds) {
            Product product = new Product();
            product.setId(100L + variantId);
            product.setName("Product " + variantId);
            UserAccount seller = new UserAccount();
            seller.setId(7L);
            product.setSeller(seller);

            ProductVariant variant = new ProductVariant();
            variant.setId(variantId);
            variant.setSku("SKU-" + variantId);
            variant.setProduct(product);
            variant.setPrice(new BigDecimal("25.00"));
            variants.add(variant);

            ProductImage primaryImage = new ProductImage();
            primaryImage.setProduct(product);
            primaryImage.setDisplayOrder(1);
            primaryImage.setImageUrl("https://cdn.example.com/" + product.getId() + ".jpg");
            images.add(primaryImage);
        }

        when(productVariantRepository.findWithProductByIdIn(anyCollection())).thenReturn(variants);
        when(productImageRepository.findByProduct_IdInOrderByProduct_IdAscDisplayOrderAsc(anyCollection()))
                .thenReturn(images);

        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
    }
}
