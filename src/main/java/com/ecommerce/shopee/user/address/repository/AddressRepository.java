package com.ecommerce.shopee.user.address.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.user.address.model.AddressModel;

public interface AddressRepository extends JpaRepository<AddressModel,Long> {
    
}
