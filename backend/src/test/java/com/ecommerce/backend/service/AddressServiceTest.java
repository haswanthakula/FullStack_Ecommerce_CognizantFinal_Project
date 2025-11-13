package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.Address;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.AddressRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private AddressRepository addressRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private AddressService addressService;

    @Test
    void getAddresses_returnsList() {
        UUID userId = UUID.randomUUID();
        Address a1 = new Address();
        Address a2 = new Address();
        List<Address> expected = List.of(a1, a2);

        when(addressRepo.findByUserId(userId)).thenReturn(expected);

        List<Address> result = addressService.getAddresses(userId);

        assertSame(expected, result);
        verify(addressRepo, times(1)).findByUserId(userId);
    }

    @Test
    void addAddress_savesAddress_whenUserExists() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        Address address = new Address();
        address.setName("John");

        when(userRepo.findById(userId)).thenReturn(Optional.of(user));

        addressService.addAddress(userId, address);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepo, times(1)).save(captor.capture());

        Address saved = captor.getValue();
        assertEquals("John", saved.getName());
        assertSame(user, saved.getUser());
    }

    @Test
    void addAddress_throws_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        Address address = new Address();

        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> addressService.addAddress(userId, address));
        verify(addressRepo, never()).save(any());
    }

    @Test
    void updateAddress_returnsTrueAndUpdates_whenAddressBelongsToUser() {
        UUID userId = UUID.randomUUID();
        Long addressId = 1L;

        User user = new User();
        user.setId(userId);

        Address existing = new Address();
        existing.setId(addressId);
        existing.setUser(user);
        existing.setName("Old");

        Address updated = new Address();
        updated.setName("New");
        updated.setPhone("123");
        updated.setLine("Line");
        updated.setCity("City");
        updated.setPincode("00000");

        when(addressRepo.findById(addressId)).thenReturn(Optional.of(existing));

        boolean result = addressService.updateAddress(userId, addressId, updated);

        assertTrue(result);
        assertEquals("New", existing.getName());
        assertEquals("123", existing.getPhone());
        assertEquals("Line", existing.getLine());
        assertEquals("City", existing.getCity());
        assertEquals("00000", existing.getPincode());
        verify(addressRepo, times(1)).save(existing);
    }

    @Test
    void updateAddress_returnsFalse_whenAddressNotFound() {
        UUID userId = UUID.randomUUID();
        Long addressId = 2L;

        when(addressRepo.findById(addressId)).thenReturn(Optional.empty());

        boolean result = addressService.updateAddress(userId, addressId, new Address());

        assertFalse(result);
        verify(addressRepo, never()).save(any());
    }

    @Test
    void updateAddress_returnsFalse_whenUserMismatch() {
        UUID userId = UUID.randomUUID();
        Long addressId = 3L;

        User other = new User();
        other.setId(UUID.randomUUID());

        Address existing = new Address();
        existing.setId(addressId);
        existing.setUser(other);

        when(addressRepo.findById(addressId)).thenReturn(Optional.of(existing));

        boolean result = addressService.updateAddress(userId, addressId, new Address());

        assertFalse(result);
        verify(addressRepo, never()).save(any());
    }

    @Test
    void deleteAddress_returnsTrue_andDeletes_whenAddressBelongsToUser() {
        UUID userId = UUID.randomUUID();
        Long addressId = 4L;

        User user = new User();
        user.setId(userId);

        Address existing = new Address();
        existing.setId(addressId);
        existing.setUser(user);

        when(addressRepo.findById(addressId)).thenReturn(Optional.of(existing));

        boolean result = addressService.deleteAddress(userId, addressId);

        assertTrue(result);
        verify(addressRepo, times(1)).delete(existing);
    }

    @Test
    void deleteAddress_returnsFalse_whenAddressNotFound() {
        UUID userId = UUID.randomUUID();
        Long addressId = 5L;

        when(addressRepo.findById(addressId)).thenReturn(Optional.empty());

        boolean result = addressService.deleteAddress(userId, addressId);

        assertFalse(result);
        verify(addressRepo, never()).delete(any());
    }

    @Test
    void deleteAddress_returnsFalse_whenUserMismatch() {
        UUID userId = UUID.randomUUID();
        Long addressId = 6L;

        User other = new User();
        other.setId(UUID.randomUUID());

        Address existing = new Address();
        existing.setId(addressId);
        existing.setUser(other);

        when(addressRepo.findById(addressId)).thenReturn(Optional.of(existing));

        boolean result = addressService.deleteAddress(userId, addressId);

        assertFalse(result);
        verify(addressRepo, never()).delete(any());
    }
}
