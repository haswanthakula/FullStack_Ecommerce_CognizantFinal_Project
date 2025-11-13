package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.DeliveryAgent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryAgentRepositoryTest {

    @Mock private DeliveryAgentRepository repo;

    @Test
    void findAll_returnsList() {
        DeliveryAgent a = new DeliveryAgent();
        when(repo.findAll()).thenReturn(List.of(a));

        var res = repo.findAll();
        assertEquals(1, res.size());
    }
}
