package com.ecommerce.shopee.engagement.notification.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.engagement.notification.Notification;
import com.ecommerce.shopee.engagement.notification.dto.NotificationRequest;
import com.ecommerce.shopee.engagement.notification.dto.NotificationResponse;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isRead", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Notification toEntity(NotificationRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "isRead", source = "read")
    NotificationResponse toResponse(Notification entity);
}
