package com.ecommerce.shopee.user.address.service;

import java.util.List;

import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;

public interface AddressService {

    List<AddressResponse> getAllAddresses(Long userId);

    AddressResponse getAddressById(Long userId, Long addressId);

    AddressResponse updateAddress(
        Long userId,
        Long addressId,
        UpdateAddressRequest request
    );

    AddressResponse addAddress(
        Long userId,
        UpdateAddressRequest request
    );

    AddressResponse setDefaultAddress(
        Long userId,
        Long addressId
    );

    void deleteAddress(
        Long userId,
        Long addressId
    );
}
