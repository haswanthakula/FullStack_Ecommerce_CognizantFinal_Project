package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WishlistProductDTO {
    private String id;
    private String title;
    private String thumbnail;
    private String description;
    private double price;
}
