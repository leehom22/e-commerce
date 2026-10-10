package com.ecommerce.shopee.audit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class AuditLogRequest {
    private Long userId;

    @NotBlank
    private String action;

    @NotBlank
    private String entity;

    Long entityId;

    @Size(max = 45)
    private String description;
}
