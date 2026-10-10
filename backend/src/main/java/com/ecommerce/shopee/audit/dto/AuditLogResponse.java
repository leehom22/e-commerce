package com.ecommerce.shopee.audit.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class AuditLogResponse {
    private Long id;
    private Long userId;
    
    private AuditAction action;
    private String entity;
    private Long entityId;
    private String ipAddress;
    private LocalDateTime createdAt;
}
