package com.ecommerce.shopee.audit.controller;

import com.ecommerce.shopee.audit.dto.*;
import com.ecommerce.shopee.audit.service.AuditLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor 
@Tag(name = "Audit Logs", description = "Infrastructure and audit trail APIs")
public class AuditLogController {
    private final AuditLogService service;

    @PostMapping
    @Operation(summary = "Create audit log")
    public ResponseEntity<AuditLogResponse> create(@Valid @RequestBody AuditLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public AuditLogResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/user/{userId}")
    public List<AuditLogResponse> getByUser(@PathVariable Long userId) { return service.getByUser(userId); }

    @GetMapping("/entity/{entity}")
    public List<AuditLogResponse> getByEntity(@PathVariable String entity) { return service.getByEntity(entity); }
}
