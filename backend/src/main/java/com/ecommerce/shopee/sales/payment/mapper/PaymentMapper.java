package com.ecommerce.shopee.sales.payment.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.sales.payment.Payment;
import com.ecommerce.shopee.sales.payment.dto.PaymentRequest;
import com.ecommerce.shopee.sales.payment.dto.PaymentResponse;

@Mapper (componentModel = "spring")
public interface PaymentMapper {
    @Mapping (target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paidAt", ignore = true)
    Payment toEntity(PaymentRequest request);

    @Mapping(source = "order.id", target = "orderId")
    PaymentResponse toResponse(Payment entity);
}
