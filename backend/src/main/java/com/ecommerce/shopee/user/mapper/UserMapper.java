package com.ecommerce.shopee.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, uses = {
        AddressMapper.class })
public interface UserMapper {
    @Mapping(target = "firstName", source = "userProfile.firstName")
    @Mapping(target = "lastName", source = "userProfile.lastName")
    @Mapping(target = "phone", source = "userProfile.phone")
    @Mapping(target = "dob", source = "userProfile.dob")
    @Mapping(target = "avatarUrl", source = "userProfile.avatarUrl")
    @Mapping(target = "addresses", source = "userProfile.addresses")
    UserResponse toResponse(UserAccount userAccount);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userAccount", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    UserProfile toProfile(String firstName, String lastName, String phone,
            java.time.LocalDate dob, String avatarUrl);
}
