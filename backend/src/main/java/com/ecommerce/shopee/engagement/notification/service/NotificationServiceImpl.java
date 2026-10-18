package com.ecommerce.shopee.engagement.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.engagement.notification.Notification;
import com.ecommerce.shopee.engagement.notification.dto.NotificationRequest;
import com.ecommerce.shopee.engagement.notification.dto.NotificationResponse;
import com.ecommerce.shopee.engagement.notification.mapper.NotificationMapper;
import com.ecommerce.shopee.engagement.notification.repository.NotificationRepository;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service 
@Transactional 
public class NotificationServiceImpl implements NotificationService{
    private final NotificationRepository repository;
    private final NotificationMapper mapper;
    private final UserAccountRepository userAccountRepository;

    public NotificationServiceImpl(
            NotificationRepository repository,
            NotificationMapper mapper,
            UserAccountRepository userAccountRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.userAccountRepository = userAccountRepository;
    }

    public NotificationResponse create(NotificationRequest request) {
        UserAccount user = userAccountRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        Notification notification = mapper.toEntity(request);
        notification.setUser(user);
        notification.setRead(false);
        return mapper.toResponse(repository.save(notification));
    }

    @Transactional(readOnly = true)
    public NotificationResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id)));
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
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
        n.setRead(true);
        return mapper.toResponse(repository.save(n));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Notification not found: " + id);
        repository.deleteById(id);
    }
}
