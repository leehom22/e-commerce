package com.ecommerce.shopee.engagement.notification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.engagement.notification.dto.NotificationRequest;
import com.ecommerce.shopee.engagement.notification.dto.NotificationResponse;
import com.ecommerce.shopee.engagement.notification.service.NotificationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@RestController
@RequestMapping ("/api/notifications")
@Tag (name = "Notifications", description = "Customer notification APIs")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping 
    @Operation (summary = "Create notification")
    public ResponseEntity<NotificationResponse> create(
        @Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping ("/{id}")
    public NotificationResponse getById(
        @PathVariable Long id
    ) { 
        return service.getById(id); 
    }

    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getByUser(
            @PathVariable Long userId,
            @RequestParam (defaultValue = "false") boolean unreadOnly) {
        return service.getByUser(userId, unreadOnly);
    }

    @PatchMapping ("/{id}/read")
    @Operation(summary = "Mark notification as read")
    public NotificationResponse markAsRead(
        @PathVariable Long id
    ) { 
        return service.markAsRead(id); 
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus (HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable Long id
    ) { 
        service.delete(id);
    }
}
