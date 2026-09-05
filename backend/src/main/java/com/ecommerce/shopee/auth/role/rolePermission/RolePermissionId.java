package com.ecommerce.shopee.auth.role.rolePermission;

import java.io.Serializable;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolePermissionId implements Serializable{
    private Long role;
    private Long permission;

    @Override
    public boolean equals(Object o){
        if(this == o){
            return true;
        }

        if(!(o instanceof RolePermissionId)){
            return false;
        }

        RolePermissionId that = (RolePermissionId) o;

        return Objects.equals(role, that.role)
                && Objects.equals(that, that.permission);
    }

    @Override
    public int hashCode(){
        return Objects.hash(role,permission);
    }
}
