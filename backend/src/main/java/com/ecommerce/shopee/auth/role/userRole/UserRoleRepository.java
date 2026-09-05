package com.ecommerce.shopee.auth.role.userRole;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    
    @Query(
        """
            SELECT ur
            FROM UserRole ur
            JOIN FETCH ur.role
            WHERE ur.userAccount.id = :userAccountId     
        """
    )
    List<UserRole> findByUserAccountId(@Param("userAccountId") Long userAccountId);
}
