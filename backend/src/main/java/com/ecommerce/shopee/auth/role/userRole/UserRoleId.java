package com.ecommerce.shopee.auth.role.userRole;

import java.io.Serializable;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRoleId implements Serializable {
    private Long userAccount;
    private Long role;

    @Override
    public boolean equals(Object o){
        if(this == o){
            return true;
        }

        if(!(o instanceof UserRoleId)) {
            return false;
        }
        
        // Converts o from Object to UserRoleId
        UserRoleId that = (UserRoleId) o;

        return Objects.equals(userAccount, that.userAccount)
                && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode(){
        return Objects.hash(userAccount,role);
    }
}
