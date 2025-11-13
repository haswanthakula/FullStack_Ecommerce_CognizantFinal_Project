package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDTO {
    private String productId;

    private String name;
    private double price;
    private int qty;

    private String unit;
    private String brand;
    private String category;
    private String sku;
    private String description;
    private String image;
}
