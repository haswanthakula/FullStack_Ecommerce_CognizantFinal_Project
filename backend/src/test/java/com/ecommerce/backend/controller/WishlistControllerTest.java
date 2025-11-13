package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.WishlistProductDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.WishlistItem;
import com.ecommerce.backend.service.WishlistService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WishlistControllerTest {

    @Mock private WishlistService wishlistService;
    @InjectMocks private WishlistController controller;

    @Test
    void getWishlist_returnsDTOs() {
        UUID userId = UUID.randomUUID();
        WishlistItem w = new WishlistItem(); Product p = new Product(); p.setId("p"); p.setTitle("t"); p.setPrice(1.0); p.setThumbnail("img"); p.setDescription("d"); w.setProduct(p);
        when(wishlistService.getWishlistByUser(userId)).thenReturn(List.of(w));

        ResponseEntity<List<WishlistProductDTO>> res = controller.getWishlist(userId);
        assertEquals(200, res.getStatusCode().value());
        assertEquals(1, res.getBody().size());
    }

    @Test
    void addAndRemove_callsService() {
        UUID userId = UUID.randomUUID();
        String pid = "p";
        controller.addToWishlist(userId, pid);
        controller.removeFromWishlist(userId, pid);

        verify(wishlistService).addToWishlist(userId, pid);
        verify(wishlistService).removeFromWishlist(userId, pid);
    }
}
