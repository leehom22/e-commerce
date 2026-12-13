package com.ecommerce.shopee.user.address;

import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AddressRepository extends JpaRepository<Address,Long> {
    Optional<Address> findByIdAndUserProfile_UserAccount_Id(
        Long addressId,
        Long userId
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Address a SET a.defaultAddress = CASE WHEN a.id = :selectedId THEN true ELSE false END "
            + "WHERE a.userProfile.userAccount.id = :userId")
    int setDefaultAddressForUser(
            @Param("userId") Long userId,
            @Param("selectedId") Long selectedId);

}
