package com.ecommerce.shopee.user.address.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.address.AddressRepository;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;
import com.ecommerce.shopee.user.mapper.AddressMapper;
import com.ecommerce.shopee.user.mapper.UserMapper;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.ecommerce.shopee.user.userProfile.UserProfileRepository;

@Service
public class AddressServiceImpl implements AddressService {

    private final UserProfileRepository userProfileRepository;
    private final AddressRepository addressRepository;
    private final UserMapper userMapper;
    private final AddressMapper addressMapper;

    public AddressServiceImpl(
            UserProfileRepository userProfileRepository,
            AddressRepository addressRepository,
            AddressMapper addressMapper,
            UserMapper userMapper) {
        this.userProfileRepository = userProfileRepository;
        this.addressRepository = addressRepository;
        this.userMapper = userMapper;
        this.addressMapper = addressMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(Long userId) {

        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));

        return userProfile.getAddresses()
                .stream()
                .map(addressMapper::toAddressResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(
            Long userId,
            Long addressId) {
        Address address = addressRepository
                .findByIdAndUserProfileId(addressId, getUserProfileId(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        return addressMapper.toAddressResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(
            Long userId,
            Long addressId,
            UpdateAddressRequest request) {
        Long userProfileId = getUserProfileId(userId);

        Address address = addressRepository
                .findByIdAndUserProfileId(addressId, userProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        address.setReceiverName(request.getReceiverName());
        address.setPhone(request.getPhone());
        address.setCountry(request.getCountry());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setPostcode(request.getPostcode());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());

        Address savedAddress = addressRepository.save(address);

        return addressMapper.toAddressResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse addAddress(
            Long userId,
            UpdateAddressRequest request) {
        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));

        Address address = addressMapper.toAddress(request);

        // Connect address to profile
        userProfile.addAddress(address);

        // Save address
        Address savedAddress = addressRepository.save(address);

        return addressMapper.toAddressResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(
            Long userId,
            Long addressId) {
        Long userProfileId = getUserProfileId(userId);

        Address selectedAddress = addressRepository
                .findByIdAndUserProfileId(addressId, userProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        // Get all address belonging to this user
        List<Address> addresses = addressRepository.findByUserProfileId(userProfileId);

        // Remove default status from all address
        for (Address address : addresses) {
            address.setDefaultAddress(false);
        }

        // Set selected address as default
        selectedAddress.setDefaultAddress(true);

        addressRepository.saveAll(addresses);

        return addressMapper.toAddressResponse(selectedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(
            Long userId,
            Long addressId) {
        Long userProfileId = getUserProfileId(userId);

        Address address = addressRepository
                .findByIdAndUserProfileId(addressId, userProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        addressRepository.delete(address);
    }

    private Long getUserProfileId(Long userId) {
        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));

        return userProfile.getId();
    }

}
