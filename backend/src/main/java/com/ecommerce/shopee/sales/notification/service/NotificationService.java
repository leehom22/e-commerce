package com.ecommerce.shopee.sales.notification.service;

import java.util.List;

import com.ecommerce.shopee.sales.notification.dto.NotificationRequest;
import com.ecommerce.shopee.sales.notification.dto.NotificationResponse;

public interface NotificationService {
    NotificationResponse create(NotificationRequest request);
    NotificationResponse getById(Long id);
    List<NotificationResponse> getByUser(Long userId, boolean unreadOnly);
    NotificationResponse markAsRead(Long id);
    void delete(Long id);
}
