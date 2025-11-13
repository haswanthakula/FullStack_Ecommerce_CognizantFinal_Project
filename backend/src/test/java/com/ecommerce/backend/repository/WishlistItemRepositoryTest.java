package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.WishlistItem;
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
class WishlistItemRepositoryTest {

    @Mock private WishlistItemRepository repo;

    @Test
    void findByUserId_returnsList() {
        UUID userId = UUID.randomUUID();
        WishlistItem w = new WishlistItem();
        when(repo.findByUserId(userId)).thenReturn(List.of(w));

        var res = repo.findByUserId(userId);
        assertEquals(1, res.size());
    }

    @Test
    void findByUserIdAndProductId_returnsOptional() {
        UUID userId = UUID.randomUUID();
        String pid = "p";
        WishlistItem w = new WishlistItem();
        when(repo.findByUserIdAndProductId(userId, pid)).thenReturn(Optional.of(w));

        var o = repo.findByUserIdAndProductId(userId, pid);
        assertTrue(o.isPresent());
    }
}
