package com.ecommerce.shopee.user.userProfile.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.shopee.user.address.model.AddressModel;
import com.ecommerce.shopee.user.userAccount.model.UserAccount;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(length = 20)
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    // UserAccount 1 : 1 UserProfile
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        nullable = false,
        unique = true
    )
    @JsonBackReference
    private UserAccount userAccount;

    // UserProfile 1 : N Address
    @OneToMany(
        mappedBy = "userProfile",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("defaultAddress DESC, id ASC")
    @JsonManagedReference
    private List<AddressModel> addresses = new ArrayList<>();

    public void addAddress(AddressModel address) {
        addresses.add(address);
        address.setUserProfile(this);
    }

    public void removeAddress(AddressModel address) {
        addresses.remove(address);
        address.setUserProfile(null);
    }
}