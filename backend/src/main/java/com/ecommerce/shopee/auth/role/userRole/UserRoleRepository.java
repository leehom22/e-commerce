package com.ecommerce.shopee.auth.role.userRole;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ecommerce.shopee.auth.role.type.RoleType;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    @Query("""
            SELECT CASE WHEN COUNT(ur) > 0 THEN true ELSE false END
            FROM UserRole ur
            WHERE ur.userAccount.id = :userAccountId AND ur.role.name = :roleName
            """)
    boolean existsByUserAccountIdAndRoleName(
            @Param("userAccountId") Long userAccountId,
            @Param("roleName") RoleType roleName);
    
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
