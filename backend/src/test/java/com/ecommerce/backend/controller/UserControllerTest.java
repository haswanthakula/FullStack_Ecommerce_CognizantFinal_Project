package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;
    @Mock private HttpServletRequest request;
    @InjectMocks private UserController controller;

    @Test
    void registerUser_validatesAndRegisters() {
        User u = new User(); u.setEmail("e@e"); u.setUsername("u"); u.setPassword("p");
        when(userService.emailExists("e@e")).thenReturn(false);
        when(userService.usernameExists("u")).thenReturn(false);
        when(userService.register(any())).thenReturn(u);

        ResponseEntity<?> res = controller.registerUser(u);
        assertEquals(200, res.getStatusCode().value());
    }

    @Test
    void checkEmail_and_checkUsername() {
        when(userService.emailExists("a@a")).thenReturn(true);
        when(userService.usernameExists("usr")).thenReturn(false);

        assertEquals(true, controller.checkEmail("a@a").getBody());
        assertEquals(false, controller.checkUsername("usr").getBody());
    }
}
