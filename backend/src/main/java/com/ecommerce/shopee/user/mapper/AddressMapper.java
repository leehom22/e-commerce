package com.ecommerce.shopee.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;

@Mapper(componentModel = "spring",
    nullValuePropertyMappingStrategy =
        NullValuePropertyMappingStrategy.IGNORE
)
public interface AddressMapper {
    AddressResponse toAddressResponse(Address address);

    @Mapping(target = "id", ignore = true) 
    @Mapping(target = "defaultAddress", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userProfile", ignore = true)
    Address toAddress(
        UpdateAddressRequest request
    );
}
