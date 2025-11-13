package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private UUID id;
    private String cardType;
    private String cardName;
    private String cardMasked;
    private String cardLast4;
    private String expiry;

    private String cardNumber;
}
