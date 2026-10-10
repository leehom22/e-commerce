package com.ecommerce.shopee.audit.service;

import java.util.List;

import com.ecommerce.shopee.audit.dto.AuditLogRequest;
import com.ecommerce.shopee.audit.dto.AuditLogResponse;

public interface AuditLogService {
    AuditLogResponse create(AuditLogRequest request);
    AuditLogResponse getById(Long id);
    List<AuditLogResponse> getByUser(Long userId);
    List<AuditLogResponse> getByEntity(String entity);
}
