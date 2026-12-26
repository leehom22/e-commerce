package com.ecommerce.shopee.user.userAccount;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

public interface UserAccountRepository extends JpaRepository<UserAccount,Long> {
    Optional<UserAccount> findByEmail(String email);

    @EntityGraph(attributePaths = {"userProfile", "userProfile.addresses"})
    @Query("SELECT DISTINCT u FROM user_account u")
    List<UserAccount> findAllWithProfile();

    @EntityGraph(attributePaths = {"userProfile", "userProfile.addresses"})
    Optional<UserAccount> findWithProfileById(Long id);
}
