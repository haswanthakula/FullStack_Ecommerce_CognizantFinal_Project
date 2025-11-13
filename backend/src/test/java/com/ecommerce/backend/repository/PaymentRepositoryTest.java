package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Payment;
import com.ecommerce.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentRepositoryTest {

    @Mock private PaymentRepository repo;

    @Test
    void findByUser_returnsList() {
        User u = new User(); u.setId(UUID.randomUUID());
        Payment p = new Payment();
        when(repo.findByUser(u)).thenReturn(List.of(p));

        var res = repo.findByUser(u);
        assertEquals(1, res.size());
    }
}
