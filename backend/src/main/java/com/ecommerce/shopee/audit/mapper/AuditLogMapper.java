package com.ecommerce.shopee.audit.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.audit.AuditLog;
import com.ecommerce.shopee.audit.dto.AuditLogRequest;
import com.ecommerce.shopee.audit.dto.AuditLogResponse;

@Mapper (componentModel = "spring")
public interface AuditLogMapper {
    @Mapping(target="id", ignore=true)
    @Mapping(target="ipAddress", ignore=true)
    @Mapping (target="createdAt", ignore=true)
    AuditLog toEntity(AuditLogRequest request);
    
    AuditLogResponse toResponse(AuditLog entity);
}
