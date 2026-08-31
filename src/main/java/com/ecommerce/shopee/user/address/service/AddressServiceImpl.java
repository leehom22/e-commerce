package com.ecommerce.shopee.user.address.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.address.AddressRepository;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.ecommerce.shopee.user.userProfile.UserProfileRepository;

import jakarta.transaction.Transactional;

@Service
public class AddressServiceImpl implements AddressService {

    private final UserProfileRepository userProfileRepository;
    private final AddressRepository addressRepository;

    public AddressServiceImpl(
            UserProfileRepository userProfileRepository,
            AddressRepository addressRepository) {
        this.userProfileRepository = userProfileRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    public List<AddressResponse> getAllAddresses(Long userId) {

        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        return userProfile.getAddresses()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public AddressResponse getAddressById(
            Long userId,
            Long addressId) {
        Address address = addressRepository
                .findByIdAndUserProfileId(addressId, getUserProfileId(userId))
                .orElseThrow(() -> new RuntimeException("Address not found"));

        return toResponse(address);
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
                .orElseThrow(() -> new RuntimeException("Address not found"));

        address.setReceiverName(request.getReceiverName());
        address.setPhone(request.getPhone());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setPostcode(request.getPostcode());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());

        Address savedAddress = addressRepository.save(address);

        return toResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse addAddress(
            Long userId,
            UpdateAddressRequest request) {
        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        Address address = new Address();

        address.setReceiverName(request.getReceiverName());
        address.setPhone(request.getPhone());
        address.setCountry(request.getCountry());
        address.setState(request.getState());
        address.setCity(request.getCity());
        address.setPostcode(request.getPostcode());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());

        // Connect address to profile
        userProfile.addAddress(address);

        // Save address
        Address savedAddress = addressRepository.save(address);

        return toResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(
            Long userId,
            Long addressId) {
        Long userProfileId = getUserProfileId(userId);

        Address selectedAddress = addressRepository
                .findByIdAndUserProfileId(addressId, userProfileId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        // Get all address belonging to this user
        List<Address> addresses = addressRepository.findByUserProfileId(userProfileId);

        // Remove default status from all address
        for (Address address : addresses) {
            address.setDefaultAddress(false);
        }

        // Set selected address as default
        selectedAddress.setDefaultAddress(true);

        addressRepository.saveAll(addresses);

        return toResponse(selectedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(
            Long userId,
            Long addressId) {
        Long userProfileId = getUserProfileId(userId);

        Address address = addressRepository
                .findByIdAndUserProfileId(addressId, userProfileId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        addressRepository.delete(address);
    }

    private Long getUserProfileId(Long userId) {
        UserProfile userProfile = userProfileRepository
                .findByUserAccountId(userId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        return userProfile.getId();
    }

    private AddressResponse toResponse(Address address) {
        AddressResponse response = new AddressResponse();

        response.setId(address.getId());
        response.setReceiverName(address.getReceiverName());
        response.setPhone(address.getPhone());
        response.setState(address.getState());
        response.setCity(address.getCity());
        response.setPostcode(address.getPostcode());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setDefaultAddress(address.getDefaultAddress());

        return response;
    }
}
