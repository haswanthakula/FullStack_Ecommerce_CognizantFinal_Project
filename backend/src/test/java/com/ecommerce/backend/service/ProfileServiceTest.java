package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.Address;
import com.ecommerce.backend.entity.Payment;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock private UserRepository userRepo;
    @Mock private AddressRepository addressRepo;
    @Mock private PaymentRepository paymentRepo;
    @Mock private OrderRepository orderRepo;
    @Mock private WishlistItemRepository wishlistRepo;
    @Mock private CartItemRepository cartItemRepo;

    @InjectMocks private ProfileService profileService;

    @Test
    void getProfile_buildsDTO() {
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId); user.setFirstName("F"); user.setLastName("L"); user.setEmail("e"); user.setPhone("p");
        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(addressRepo.findByUserId(userId)).thenReturn(List.of(new Address()));
        when(paymentRepo.findByUser(user)).thenReturn(List.of(new Payment()));
        when(orderRepo.findByUserId(userId)).thenReturn(List.of());
        when(wishlistRepo.findByUserId(userId)).thenReturn(List.of());

        var dto = profileService.getProfile(userId);
        assertEquals("F", dto.getFirstName());
        assertEquals("Verified User", dto.getRole());
    }

    @Test
    void getHeaderStats_countsCorrectly() {
        UUID userId = UUID.randomUUID();
        when(wishlistRepo.findByUserId(userId)).thenReturn(List.of(new com.ecommerce.backend.entity.WishlistItem(), new com.ecommerce.backend.entity.WishlistItem(), new com.ecommerce.backend.entity.WishlistItem()));
        when(cartItemRepo.findByUserId(userId)).thenReturn(List.of(new com.ecommerce.backend.entity.CartItem(), new com.ecommerce.backend.entity.CartItem()));
        User user = new User(); user.setId(userId);
        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(paymentRepo.findByUser(user)).thenReturn(List.of(new Payment()));

        var stats = profileService.getHeaderStats(userId);
        assertEquals(3, stats.getWishlistCount());
        assertEquals(2, stats.getCartCount());
        assertEquals(1, stats.getSavedCardCount());
    }

    @Test
    void isEmailTaken_works() {
        UUID id = UUID.randomUUID();
        User u = new User(); u.setId(UUID.randomUUID());
        when(userRepo.findByEmail("a@a")).thenReturn(Optional.of(u));
        assertTrue(profileService.isEmailTaken("a@a", id));
        when(userRepo.findByEmail("b@b")).thenReturn(Optional.empty());
        assertFalse(profileService.isEmailTaken("b@b", id));
    }
}
