package com.ecommerce.shopee.user.userProfile.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.user.userProfile.model.UserProfile;

public interface UserRepository extends JpaRepository<UserProfile,Long>{
    
}
