package com.ecommerce.shopee.auth.role;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;

import com.ecommerce.shopee.auth.role.type.RoleType;

@ExtendWith(MockitoExtension.class)
class RoleDataInitializerTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private ApplicationArguments applicationArguments;

    @Test
    void createsRolesThatDoNotExistYet() {
        when(roleRepository.findByName(any(RoleType.class))).thenReturn(Optional.empty());

        new RoleDataInitializer(roleRepository).run(applicationArguments);

        verify(roleRepository, times(RoleType.values().length)).findByName(any(RoleType.class));
        verify(roleRepository).saveAll(anyIterable());
    }

    @Test
    void doesNotInsertRolesThatAlreadyExist() {
        when(roleRepository.findByName(any(RoleType.class)))
                .thenAnswer(invocation -> Optional.of(new Role(1L, invocation.getArgument(0))));

        new RoleDataInitializer(roleRepository).run(applicationArguments);

        verify(roleRepository, times(RoleType.values().length)).findByName(any(RoleType.class));
        verify(roleRepository, org.mockito.Mockito.never()).saveAll(anyIterable());
    }
}
