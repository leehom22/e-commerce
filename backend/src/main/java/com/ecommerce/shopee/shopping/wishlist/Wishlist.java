package com.ecommerce.shopee.shopping.wishlist;

import java.time.LocalDateTime;

import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.user.userAccount.UserAccount;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
    id, userId, variant, createdAt
*/
@Entity 
@Table (
    name = "wishlist",
    uniqueConstraints = @UniqueConstraint (
        name = "uk_wishlist_user_variant",
        columnNames = {"user_id", "variant_id"}
    )
)
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Schema (description = "Wishlist item")
public class Wishlist {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount userAccount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
