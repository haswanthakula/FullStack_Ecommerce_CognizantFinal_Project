package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.PaymentDTO;
import com.ecommerce.backend.service.PaymentService;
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
class PaymentControllerTest {

    @Mock private PaymentService paymentService;
    @InjectMocks private PaymentController controller;

    @Test
    void getUserCards_returnsOk() {
        UUID userId = UUID.randomUUID();
        when(paymentService.getCardsByUserId(userId)).thenReturn(List.of(new PaymentDTO()));

        ResponseEntity<List<PaymentDTO>> res = controller.getUserCards(userId);
        assertEquals(200, res.getStatusCode().value());
    }

    @Test
    void saveCard_callsServiceAndReturnsOk() {
        UUID userId = UUID.randomUUID();
        PaymentDTO dto = new PaymentDTO();
        when(paymentService.saveCard(eq(userId), any())).thenReturn(List.of(dto));

        var res = controller.saveCard(userId, dto);
        assertEquals(200, res.getStatusCode().value());
    }
}
