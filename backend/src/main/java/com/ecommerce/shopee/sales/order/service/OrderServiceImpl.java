package com.ecommerce.shopee.sales.order.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.sales.order.component.OrderItemFactory;
import com.ecommerce.shopee.sales.order.component.OrderPricingCalculator;
import com.ecommerce.shopee.sales.order.component.OrderInventoryCoordinator;
import com.ecommerce.shopee.sales.order.component.OrderCouponCoordinator;
import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.mapper.OrderMapper;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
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
    private final OrderMapper orderMapper;
    private final OrderItemFactory itemFactory;
    private final OrderPricingCalculator pricingCalculator;
    private final OrderInventoryCoordinator inventoryCoordinator;
    private final OrderCouponCoordinator couponCoordinator;

    public OrderServiceImpl(OrderRepository orderRepository, AddressRepository addressRepository,
            UserAccountRepository userAccountRepository, OrderMapper orderMapper,
            OrderItemFactory itemFactory, OrderPricingCalculator pricingCalculator,
            OrderInventoryCoordinator inventoryCoordinator, OrderCouponCoordinator couponCoordinator) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.userAccountRepository = userAccountRepository;
        this.orderMapper = orderMapper;
        this.itemFactory = itemFactory;
        this.pricingCalculator = pricingCalculator;
        this.inventoryCoordinator = inventoryCoordinator;
        this.couponCoordinator = couponCoordinator;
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

        order.setItems(itemFactory.create(order, request.items()));
        pricingCalculator.calculate(order);
        couponCoordinator.apply(order, request.couponId());
        inventoryCoordinator.deduct(request.items());

        Order savedOrder = orderRepository.save(order);
        couponCoordinator.recordRedemption(savedOrder);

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
            inventoryCoordinator.restore(order);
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
        inventoryCoordinator.restore(order);
        orderRepository.save(order);
    }

    @Override
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }

}
