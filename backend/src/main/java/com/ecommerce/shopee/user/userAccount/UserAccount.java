package com.ecommerce.shopee.user.userAccount;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRole;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity(name="user_account")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash",nullable = false, length = 60)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String passwordHash;

    private Boolean enabled;
    private Boolean locked;
    
    @CreationTimestamp
    @Column(updatable = false,name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy="userAccount",cascade=CascadeType.ALL,orphanRemoval = true)
    @JsonManagedReference
    private UserProfile userProfile; 

    @OneToMany(mappedBy = "userAccount", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude          // Prevents Lombok infinite recursion
    @EqualsAndHashCode.Exclude // Prevents Lombok infinite recursion
    private Set<UserRole> userRoles = new HashSet<>();
    // Convenient helper method
    public boolean hasRole(RoleType roleType) {
        return userRoles != null && userRoles.stream()
                .anyMatch(ur -> ur.getRole().getName() == roleType);
    }

}
