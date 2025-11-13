package com.ecommerce.backend.service;

import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.CartItemRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private ProductRepository productRepo;

    @InjectMocks
    private CartService cartService;

    @Test
    void getCartByUser_callsRepository() {
        UUID userId = UUID.randomUUID();
        when(cartRepo.findByUserId(userId)).thenReturn(List.of(new CartItem()));

        var list = cartService.getCartByUser(userId);

        assertEquals(1, list.size());
        verify(cartRepo).findByUserId(userId);
    }

    @Test
    void addToCart_incrementsIfExists() {
        UUID userId = UUID.randomUUID();
        String productId = "p1";
        CartItem existing = new CartItem();
        existing.setQuantity(2);

        when(cartRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.of(existing));
        when(cartRepo.save(existing)).thenReturn(existing);

        var result = cartService.addToCart(userId, productId);

        assertEquals(3, result.getQuantity());
        verify(cartRepo).save(existing);
    }

    @Test
    void addToCart_savesNewWhenNotExists() {
        UUID userId = UUID.randomUUID();
        String productId = "p2";

        User user = new User(); user.setId(userId);
        Product product = new Product(); product.setId(productId);

        when(cartRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.empty());
        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(productRepo.findById(productId)).thenReturn(Optional.of(product));

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        when(cartRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        var saved = cartService.addToCart(userId, productId);

        verify(cartRepo).save(captor.capture());
        assertEquals(1, saved.getQuantity());
        assertSame(user, saved.getUser());
        assertSame(product, saved.getProduct());
    }

    @Test
    void updateCartItem_updates_whenExists() {
        UUID userId = UUID.randomUUID();
        String productId = "p3";
        CartItem existing = new CartItem();
        existing.setQuantity(1);

        when(cartRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.of(existing));
        when(cartRepo.save(existing)).thenReturn(existing);

        var updated = cartService.updateCartItem(userId, productId, 5);

        assertEquals(5, updated.getQuantity());
        verify(cartRepo).save(existing);
    }

    @Test
    void updateCartItem_throws_whenNotFound() {
        UUID userId = UUID.randomUUID();
        String productId = "p-missing";

        when(cartRepo.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> cartService.updateCartItem(userId, productId, 2));
    }

    @Test
    void removeFromCart_callsDelete() {
        UUID userId = UUID.randomUUID();
        String productId = "p4";

        cartService.removeFromCart(userId, productId);

        verify(cartRepo).deleteByUserIdAndProductId(userId, productId);
    }

    @Test
    void clearCart_deletesAll() {
        UUID userId = UUID.randomUUID();
        CartItem it = new CartItem();
        when(cartRepo.findByUserId(userId)).thenReturn(List.of(it));

        cartService.clearCart(userId);

        verify(cartRepo).deleteAll(List.of(it));
    }
}
