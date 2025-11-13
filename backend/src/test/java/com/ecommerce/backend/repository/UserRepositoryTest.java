package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryTest {

    @Mock private UserRepository repo;

    @Test
    void findByEmail_and_findByUsername() {
        User u = new User(); u.setId(UUID.randomUUID());
        when(repo.findByEmail("a@a")).thenReturn(Optional.of(u));
        when(repo.findByUsername("u")).thenReturn(Optional.of(u));

        assertTrue(repo.findByEmail("a@a").isPresent());
        assertTrue(repo.findByUsername("u").isPresent());
    }
}
