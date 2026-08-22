package com.ecommerce.shopee.user.userAccount.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.user.userAccount.model.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount,Long> {

}
