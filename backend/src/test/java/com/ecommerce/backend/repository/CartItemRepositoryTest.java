package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.CartItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartItemRepositoryTest {

    @Mock private CartItemRepository cartItemRepository;

    @Test
    void findByUserId_returnsList() {
        UUID userId = UUID.randomUUID();
        CartItem it = new CartItem();
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of(it));

        var res = cartItemRepository.findByUserId(userId);
        assertEquals(1, res.size());
        verify(cartItemRepository).findByUserId(userId);
    }

    @Test
    void findByUserIdAndProductId_returnsOptional() {
        UUID userId = UUID.randomUUID();
        String pid = "p";
        CartItem it = new CartItem();
        when(cartItemRepository.findByUserIdAndProductId(userId, pid)).thenReturn(Optional.of(it));

        var o = cartItemRepository.findByUserIdAndProductId(userId, pid);
        assertTrue(o.isPresent());
    }
}
