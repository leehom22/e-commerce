package com.ecommerce.shopee.sales.payment.service;

import java.util.List;

import com.ecommerce.shopee.sales.payment.dto.PaymentRequest;
import com.ecommerce.shopee.sales.payment.dto.PaymentResponse;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatusRequest;

public interface PaymentService {
    PaymentResponse create(PaymentRequest request);
    PaymentResponse getById(Long id);
    List<PaymentResponse> getByOrder(Long orderId);
    PaymentResponse updateStatus(Long id, PaymentStatusRequest request);
}
