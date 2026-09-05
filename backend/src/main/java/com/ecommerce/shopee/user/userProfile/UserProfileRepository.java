package com.ecommerce.shopee.user.userProfile;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile,Long>{
    Optional<UserProfile> findByUserAccountId(Long userAccountId);
}
