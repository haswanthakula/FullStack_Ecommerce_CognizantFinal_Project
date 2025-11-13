package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.UserSummaryDTO;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private BCryptPasswordEncoder encoder;

    @InjectMocks private UserService userService;

    @Test
    void emailAndUsernameExists_checks() {
        when(userRepository.findByEmail("a@a")).thenReturn(Optional.of(new User()));
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(new User()));

        assertTrue(userService.emailExists("a@a"));
        assertTrue(userService.usernameExists("u"));
    }

    @Test
    void register_encodesAndSaves() {
        User u = new User(); u.setPassword("pass");
        when(encoder.encode("pass")).thenReturn("hpass");
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var saved = userService.register(u);
        assertEquals("hpass", saved.getPassword());
    }

    @Test
    void getUserSummaries_mapsUsers() {
        User u = new User(); u.setId(UUID.randomUUID()); u.setFirstName("F"); u.setLastName("L");
        when(userRepository.findAll()).thenReturn(List.of(u));

        List<UserSummaryDTO> summaries = userService.getUserSummaries();
        assertEquals(1, summaries.size());
    }
}
