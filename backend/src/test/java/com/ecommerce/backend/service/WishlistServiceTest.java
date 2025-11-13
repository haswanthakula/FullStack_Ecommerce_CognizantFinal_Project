package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.entity.WishlistItem;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.repository.WishlistItemRepository;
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
class WishlistServiceTest {

    @Mock private WishlistItemRepository wishlistRepo;
    @Mock private UserRepository userRepo;
    @Mock private ProductRepository productRepo;

    @InjectMocks private WishlistService wishlistService;

    @Test
    void getWishlistByUser_callsRepository() {
        UUID userId = UUID.randomUUID();
        when(wishlistRepo.findByUserId(userId)).thenReturn(List.of(new WishlistItem()));

        var res = wishlistService.getWishlistByUser(userId);
        assertEquals(1, res.size());
        verify(wishlistRepo).findByUserId(userId);
    }

    @Test
    void addToWishlist_ignoresWhenExists() {
        UUID userId = UUID.randomUUID();
        String productId = "p1";
        when(wishlistRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.of(new WishlistItem()));

        wishlistService.addToWishlist(userId, productId);

        verify(wishlistRepo, never()).save(any());
    }

    @Test
    void addToWishlist_savesWhenNotExists() {
        UUID userId = UUID.randomUUID();
        String productId = "p2";

        User user = new User(); user.setId(userId);
        Product p = new Product(); p.setId(productId);

        when(wishlistRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.empty());
        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(productRepo.findById(productId)).thenReturn(Optional.of(p));

        wishlistService.addToWishlist(userId, productId);

        verify(wishlistRepo).save(any(WishlistItem.class));
    }

    @Test
    void removeFromWishlist_callsDelete() {
        UUID userId = UUID.randomUUID();
        String productId = "p3";

        wishlistService.removeFromWishlist(userId, productId);

        verify(wishlistRepo).deleteByUserIdAndProductId(userId, productId);
    }
}
