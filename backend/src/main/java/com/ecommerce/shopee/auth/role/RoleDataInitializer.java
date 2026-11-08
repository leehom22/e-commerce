package com.ecommerce.shopee.auth.role;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ecommerce.shopee.auth.role.type.RoleType;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(ApplicationArguments args) {
        List<Role> missingRoles = new ArrayList<>();

        for (RoleType roleType : RoleType.values()) {
            if (roleRepository.findByName(roleType).isEmpty()) {
                missingRoles.add(new Role(null, roleType));
            }
        }

        if (!missingRoles.isEmpty()) {
            roleRepository.saveAll(missingRoles);
        }
    }
}
