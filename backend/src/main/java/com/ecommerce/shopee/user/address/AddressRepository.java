package com.ecommerce.shopee.user.address;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address,Long> {
    //** Continue to define custom repository */
    List<Address> findByUserProfileId(Long userProfileId);
    Optional<Address> findByIdAndUserProfileId(
        Long addressId,
        Long userProfileId
    );
}
