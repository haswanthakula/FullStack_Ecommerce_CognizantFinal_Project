package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.CartProductDTO;
import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.service.CartService;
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
class CartControllerTest {

    @Mock private CartService cartService;
    @InjectMocks private CartController controller;

    @Test
    void getCart_returnsDTOList() {
        UUID userId = UUID.randomUUID();
        CartItem it = new CartItem();
        Product p = new Product(); p.setId("p"); p.setTitle("T"); p.setPrice(5.0); p.setThumbnail("img"); p.setDescription("d"); p.setCategory("c"); p.setBrand("b");
        it.setProduct(p); it.setQuantity(2);
        when(cartService.getCartByUser(userId)).thenReturn(List.of(it));

        ResponseEntity<List<CartProductDTO>> res = controller.getCart(userId);
        assertEquals(200, res.getStatusCode().value());
        assertEquals(1, res.getBody().size());
    }

    @Test
    void addToCart_callsService() {
        UUID userId = UUID.randomUUID();
        String pid = "p1";
        when(cartService.addToCart(userId, pid)).thenReturn(new CartItem());

        var res = controller.addToCart(userId, pid);
        assertEquals(200, res.getStatusCode().value());
        verify(cartService).addToCart(userId, pid);
    }
}
