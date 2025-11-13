package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.OrderDTO;
import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock private OrderService orderService;
    @Mock private OrderRepository orderRepository;
    @InjectMocks private OrderController controller;

    @Test
    void placeOrder_returnsBadRequest_whenServiceReturnsNull() {
        OrderDTO dto = new OrderDTO();
        when(orderService.saveOrder(dto)).thenReturn(null);

        var res = controller.placeOrder(dto);
        assertEquals(400, res.getStatusCode().value());
    }

    @Test
    void getOrderById_returnsDTO_whenFound() {
        Order o = new Order(); o.setId(1L); User u = new User(); u.setId(UUID.randomUUID()); u.setUsername("u"); u.setEmail("e"); o.setUser(u);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(o));
        when(orderService.mapToDTO(o)).thenReturn(new OrderDTO());

        ResponseEntity<OrderDTO> res = controller.getOrderById(1L);
        assertEquals(200, res.getStatusCode().value());
    }

    @Test
    void getOrdersByUser_callsRepoAndService() {
        UUID userId = UUID.randomUUID();
        Order o = new Order(); when(orderRepository.findByUserId(userId)).thenReturn(List.of(o));
        when(orderService.mapToDTO(any())).thenReturn(new OrderDTO());

        var res = controller.getOrdersByUser(userId);
        assertEquals(200, res.getStatusCode().value());
    }
}
