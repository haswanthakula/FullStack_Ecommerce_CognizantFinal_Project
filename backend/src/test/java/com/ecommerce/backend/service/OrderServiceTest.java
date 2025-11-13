package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ItemDTO;
import com.ecommerce.backend.dto.OrderDTO;
import com.ecommerce.backend.entity.DeliveryAgent;
import com.ecommerce.backend.entity.Item;
import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.DeliveryAgentRepository;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private DeliveryAgentRepository deliveryAgentRepository;

    @InjectMocks private OrderService orderService;

    @Test
    void saveOrder_returnsSavedOrder_withAssignedAgentAndItems() {
        UUID userId = UUID.randomUUID();
        OrderDTO dto = new OrderDTO();
        dto.setUserId(userId);
        dto.setSubtotal(10.0);
        dto.setShipping(2.0);
        dto.setTax(0.5);
        dto.setTotal(12.5);
        dto.setAddress("line1");
        dto.setDeliveryDate(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        dto.setOrderedDate(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        dto.setOrderedDay("Wed");
        dto.setOrderedTime("12:00");
        dto.setStatus("New");
        dto.setPaymentMethod("Card");

        ItemDTO i = new ItemDTO();
        i.setProductId("p1");
        i.setName("Item1");
        i.setPrice(5.0);
        i.setQty(2);
        dto.setItems(List.of(i));

        User user = new User(); user.setId(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        DeliveryAgent agent = new DeliveryAgent(); agent.setId(1L); agent.setName("A"); agent.setPhone("111");
        when(deliveryAgentRepository.findAll()).thenReturn(List.of(agent));

        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Order saved = orderService.saveOrder(dto);

        assertNotNull(saved);
        assertEquals(user, saved.getUser());
        assertNotNull(saved.getDeliveryAgent());
        assertEquals(1, saved.getItems().size());
    }

    @Test
    void mapToDTO_convertsProperly() {
        User user = new User(); user.setId(UUID.randomUUID()); user.setUsername("u"); user.setEmail("e@e");
        DeliveryAgent agent = new DeliveryAgent(); agent.setName("A"); agent.setPhone("111");

        Order o = new Order();
        o.setId(10L);
        o.setUser(user);
        o.setSubtotal(5.0);
        o.setShipping(1.0);
        o.setTax(0.5);
        o.setTotal(6.5);
        o.setAddress("addr");
        o.setStatus("S");
        o.setPaymentMethod("Cash");
        o.setDeliveryAgent(agent);

        Item item = new Item(); item.setProductId("p"); item.setName("n"); item.setPrice(2.0); item.setQty(1);
        item.setOrder(o);
        o.setItems(List.of(item));

        var dto = orderService.mapToDTO(o);

        assertEquals(10L, dto.getId());
        assertEquals(user.getId(), dto.getUserId());
        assertEquals(user.getUsername(), dto.getUserName());
        assertEquals(user.getEmail(), dto.getUserEmail());
        assertEquals("A", dto.getAgentName());
    }

    @Test
    void cancelOrder_setsStatusToCancelled_whenExists() {
        Order o = new Order(); o.setId(11L); o.setStatus("Active");
        when(orderRepository.findById(11L)).thenReturn(Optional.of(o));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var canceled = orderService.cancelOrder(11L);
        assertEquals("Cancelled", canceled.getStatus());
    }

    @Test
    void reorderOrder_returnsItemsAsDTO_whenExists() {
        Order o = new Order();
        Item item = new Item(); item.setProductId("p"); item.setName("n"); item.setPrice(3.0); item.setQty(2);
        item.setOrder(o);
        o.setItems(List.of(item));
        when(orderRepository.findById(12L)).thenReturn(Optional.of(o));

        var list = orderService.reorderOrder(12L);
        assertEquals(1, list.size());
        assertEquals("p", list.get(0).getProductId());
    }
}
