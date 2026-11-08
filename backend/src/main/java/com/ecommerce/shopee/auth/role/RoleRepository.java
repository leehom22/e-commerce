package com.ecommerce.shopee.auth.role;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.shopee.auth.role.type.RoleType;

public interface RoleRepository extends JpaRepository<Role,Long> {
    
    Optional<Role> findByName(RoleType name);
}
