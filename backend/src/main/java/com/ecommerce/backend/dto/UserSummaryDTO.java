package com.ecommerce.backend.dto;

import lombok.Data;

@Data
public class UserSummaryDTO {
    private String id;
    private String name;
    private String email;
    private String address;
    private int totalItems;
    private double totalPrice;
}
