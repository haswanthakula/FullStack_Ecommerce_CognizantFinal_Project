package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private UUID userId;
    private List<ItemDTO> items;

    private double subtotal;
    private double shipping;
    private double tax;
    private double total;

    private String address;
    private String deliveryDate;
    private String orderedDate;
    private String orderedDay;
    private String orderedTime;
    private String status;
    private String paymentMethod;

    private String agentName;
    private String agentPhone;

    private String userName;
    private String userEmail;

    public OrderDTO(Long id, String status, double total, String orderedDate) {
        this.id = id;
        this.status = status;
        this.total = total;
        this.orderedDate = orderedDate;
    }
}
