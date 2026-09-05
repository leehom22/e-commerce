package com.ecommerce.shopee.user.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.user.address.service.AddressService;
import com.ecommerce.shopee.user.dto.address.AddressResponse;
import com.ecommerce.shopee.user.dto.address.UpdateAddressRequest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/public/users/{userId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Get all addresses
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            @PathVariable Long userId) {
        List<AddressResponse> addresses = addressService.getAllAddresses(userId);

        return ResponseEntity.ok(addresses);
    }

    // Get specific address
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddressById(
            @PathVariable Long userId,
            @PathVariable Long addressId) {
        AddressResponse address = addressService.getAddressById(userId, addressId);

        return ResponseEntity.ok(address);
    }

    // Add address
    @PostMapping("/add")
    public ResponseEntity<AddressResponse> addAddress(
            @PathVariable Long userId,
            @RequestBody UpdateAddressRequest request) {
        AddressResponse address = addressService.addAddress(userId, request);

        return ResponseEntity.ok(address);
    }

    // Update address
    @PatchMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @RequestBody UpdateAddressRequest request) {
        AddressResponse address = addressService.updateAddress(userId, addressId, request);

        return ResponseEntity.ok(address);
    }

    // Set default address
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId) {
        AddressResponse address = addressService.setDefaultAddress(userId, addressId);

        return ResponseEntity.ok(address);
    }

    // Delete address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId) {
        addressService.deleteAddress(userId, addressId);

        return ResponseEntity.noContent().build();
    }

}
