package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.PaymentDTO;
import com.ecommerce.backend.entity.Payment;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.PaymentRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private PaymentService paymentService;

    @Test
    void saveCard_masksAndSaves_whenValid() {
        UUID userId = UUID.randomUUID();
        PaymentDTO dto = new PaymentDTO();
        dto.setCardNumber("1234123412341234");
        dto.setCardName("Test");
        dto.setCardType("Visa");
        dto.setExpiry("12/30");

        User user = new User(); user.setId(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(paymentRepository.findByUser(user)).thenReturn(List.of());

        var list = paymentService.saveCard(userId, dto);

        assertNotNull(list);
        assertEquals(0, list.size());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void getCardsByUserId_returnsEmpty_whenUserMissing() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var list = paymentService.getCardsByUserId(userId);
        assertTrue(list.isEmpty());
    }

    @Test
    void updateCard_returnsEmpty_whenMismatchOrMissing() {
        UUID userId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        when(paymentRepository.findById(cardId)).thenReturn(Optional.empty());

        assertTrue(paymentService.updateCard(userId, cardId, new PaymentDTO()).isEmpty());
    }

    @Test
    void deleteCard_returnsEmpty_whenMismatchOrMissing() {
        UUID userId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        when(paymentRepository.findById(cardId)).thenReturn(Optional.empty());

        assertTrue(paymentService.deleteCard(userId, cardId).isEmpty());
    }
}
