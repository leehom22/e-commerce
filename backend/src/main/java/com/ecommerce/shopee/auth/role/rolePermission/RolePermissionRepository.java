package com.ecommerce.shopee.auth.role.rolePermission;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermission,RolePermissionId> {
    List<RolePermission> findByRoleId(Long roleId);    
}
