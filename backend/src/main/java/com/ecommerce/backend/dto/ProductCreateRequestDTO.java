package com.ecommerce.backend.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateRequestDTO {

    @NotBlank
    @Size(max = 255)
    private String title;

    @Size(max = 1000)
    private String description;

    private BigDecimal discountPercentage;

    @NotNull
    @Positive
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer stock;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private BigDecimal averageRating;

    @NotBlank
    private String brand;

    @NotBlank
    private String category;

    @NotBlank
    private String availabilityStatus;

    @NotBlank
    private String sku;

    private Integer weightG;
    private BigDecimal widthCm;
    private BigDecimal heightCm;
    private BigDecimal depthCm;

    private String warrantyInformation;
    private String shippingInformation;
    private String returnPolicy;
    private Integer minOrderQuantity;
    private String barcode;
    private String qrCodeUrl;

    private List<String> imageUrls;
    private List<String> tags;

}
