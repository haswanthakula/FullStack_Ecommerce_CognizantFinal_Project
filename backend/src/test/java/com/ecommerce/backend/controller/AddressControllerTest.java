package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.Address;
import com.ecommerce.backend.service.AddressService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressControllerTest {

    @Mock private AddressService addressService;
    @Mock private Authentication auth;

    @InjectMocks private AddressController controller;

    @Test
    void getAddresses_returnsForbidden_whenAuthMismatch() {
        UUID userId = UUID.randomUUID();
        when(auth.getName()).thenReturn("other");

        var res = controller.getAddresses(userId, auth);
        assertEquals(403, res.getStatusCode().value());
    }

    @Test
    void getAddresses_returnsList_whenOk() {
        UUID userId = UUID.randomUUID();
        when(auth.getName()).thenReturn(userId.toString());
        when(addressService.getAddresses(userId)).thenReturn(List.of(new Address()));

        ResponseEntity<List<Address>> res = controller.getAddresses(userId, auth);
        assertEquals(200, res.getStatusCode().value());
        assertEquals(1, res.getBody().size());
    }
}
