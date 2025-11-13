package com.ecommerce.backend.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDetailResponseDTO {

    private String id;
    private String title;
    private boolean canUserReview;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPercentage;
    private BigDecimal averageRating;
    private BigDecimal rating;
    private int stock;
    private String availabilityStatus;
    private String brand;
    private String category;
    private String thumbnail;

    private SpecificationResponseDTO specifications;
    private List<String> imageUrls;
    private List<ReviewResponseDTO> reviews;

}
