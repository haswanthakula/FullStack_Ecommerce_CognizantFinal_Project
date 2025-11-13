package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartProductDTO {
    private String id;
    private String title;
    private String thumbnail;
    private String description;
    private double price;
    private int quantity;
    private String category;
    private String brand;
    private String unit;

}
