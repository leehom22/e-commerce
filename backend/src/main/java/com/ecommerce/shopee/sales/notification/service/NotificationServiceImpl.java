package com.ecommerce.shopee.sales.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.sales.notification.Notification;
import com.ecommerce.shopee.sales.notification.dto.NotificationRequest;
import com.ecommerce.shopee.sales.notification.dto.NotificationResponse;
import com.ecommerce.shopee.sales.notification.mapper.NotificationMapper;
import com.ecommerce.shopee.sales.notification.repository.NotificationRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service 
@Transactional 
@RequiredArgsConstructor 
public class NotificationServiceImpl implements NotificationService{
    private final NotificationRepository repository;
    private final NotificationMapper mapper;

    public NotificationResponse create(NotificationRequest request) {
        Notification notification = mapper.toEntity(request);
        notification.setRead(false);
        return mapper.toResponse(repository.save(notification));
    }

    @Transactional(readOnly = true)
    public NotificationResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id)));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getByUser(Long userId, boolean unreadOnly) {
        List<Notification> result = unreadOnly
                ? repository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                : repository.findByUserIdOrderByCreatedAtDesc(userId);
        return result.stream().map(mapper::toResponse).toList();
    }

    public NotificationResponse markAsRead(Long id) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id));
        n.setRead(true);
        return mapper.toResponse(repository.save(n));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new EntityNotFoundException("Notification not found: " + id);
        repository.deleteById(id);
    }
}
