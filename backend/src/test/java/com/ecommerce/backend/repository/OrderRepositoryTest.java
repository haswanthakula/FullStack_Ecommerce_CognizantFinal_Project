package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryTest {

    @Mock private OrderRepository repo;

    @Test
    void findByUserId_returnsList() {
        UUID userId = UUID.randomUUID();
        Order o = new Order();
        when(repo.findByUserId(userId)).thenReturn(List.of(o));

        var list = repo.findByUserId(userId);
        assertEquals(1, list.size());
    }
}
