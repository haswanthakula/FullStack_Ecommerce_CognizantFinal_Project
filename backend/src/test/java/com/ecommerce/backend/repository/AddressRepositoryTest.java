package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressRepositoryTest {

    @Mock
    private AddressRepository addressRepository;

    @Test
    void findByUserId_returnsAddresses() {
        UUID userId = UUID.randomUUID();
        Address a = new Address();
        when(addressRepository.findByUserId(userId)).thenReturn(List.of(a));

        var list = addressRepository.findByUserId(userId);

        assertEquals(1, list.size());
        assertSame(a, list.get(0));
        verify(addressRepository).findByUserId(userId);
    }
}
