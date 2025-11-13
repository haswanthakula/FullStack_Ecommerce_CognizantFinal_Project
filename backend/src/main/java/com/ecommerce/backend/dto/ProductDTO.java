package com.ecommerce.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductDTO {
    private String id;
    private String title;
    private String category;
    private double price;
    private int stock;
    private double rating;
    private double averageRating;
    private String brand;
    private String thumbnail;
    private double discountPercentage;
    private String availabilityStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
