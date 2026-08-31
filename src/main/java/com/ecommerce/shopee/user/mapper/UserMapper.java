package com.ecommerce.shopee.user.mapper;

import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfile toProfile(String firstName, String lastName, String phone,
                                 java.time.LocalDate dob, String avatarUrl) {
        UserProfile profile = new UserProfile();
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setPhone(phone);
        profile.setDob(dob);
        profile.setAvatarUrl(avatarUrl);
        return profile;
    }

    public Address toAddress(UpdateAddressRequest request) {
        Address address = new Address();
        address.setReceiverName(request.getReceiverName());
        address.setPhone(request.getPhone());
        address.setCountry(request.getCountry());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setPostcode(request.getPostcode());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        return address;
    }

    public AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(address.getId(), address.getReceiverName(), address.getPhone(),
                address.getCountry(), address.getState(), address.getCity(), address.getPostcode(),
                address.getAddressLine1(), address.getAddressLine2(), address.getDefaultAddress());
    }

    public UserResponse toResponse(UserAccount account) {
        UserResponse response = new UserResponse();
        response.setId(account.getId());
        response.setEmail(account.getEmail());
        response.setEnabled(account.getEnabled());
        response.setLocked(account.getLocked());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());

        UserProfile profile = account.getUserProfile();
        if (profile != null) {
            response.setFirstName(profile.getFirstName());
            response.setLastName(profile.getLastName());
            response.setPhone(profile.getPhone());
            response.setDob(profile.getDob());
            response.setAvatarUrl(profile.getAvatarUrl());
            response.setAddresses(profile.getAddresses().stream().map(this::toAddressResponse).toList());
        }
        return response;
    }
}
