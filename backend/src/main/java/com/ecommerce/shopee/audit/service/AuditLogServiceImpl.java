package com.ecommerce.shopee.audit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.audit.dto.AuditLogRequest;
import com.ecommerce.shopee.audit.dto.AuditLogResponse;
import com.ecommerce.shopee.audit.mapper.AuditLogMapper;
import com.ecommerce.shopee.audit.repository.AuditLogRepository;

import jakarta.persistence.EntityNotFoundException;
@Service
@Transactional
public class AuditLogServiceImpl implements AuditLogService {
    // Implementation of the AuditLogService methods
    private final AuditLogRepository repository;
    private final AuditLogMapper mapper;

    public AuditLogServiceImpl(AuditLogRepository repository, AuditLogMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public AuditLogResponse create(AuditLogRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional (readOnly = true)
    public AuditLogResponse getById(Long id) {
       return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit log not found: " + id)));
    }

    @Transactional (readOnly = true)
    public List<AuditLogResponse> getByUser(Long userId){
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .map(mapper::toResponse)
            .toList();
    }

    @Transactional (readOnly = true)
    public List<AuditLogResponse> getByEntity(String entity){
        return repository.findByEntityOrderByCreatedAtDesc(entity).stream()
            .map(mapper::toResponse)
            .toList();
    }
}
