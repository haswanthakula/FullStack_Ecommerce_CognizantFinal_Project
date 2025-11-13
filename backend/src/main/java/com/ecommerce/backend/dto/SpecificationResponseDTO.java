package com.ecommerce.backend.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SpecificationResponseDTO {

    private String sku;
    private Integer weightG;
    private BigDecimal widthCm;
    private BigDecimal heightCm;
    private BigDecimal depthCm;
    private String warrantyInformation;
    private String shippingInformation;
    private String returnPolicy;
    private List<String> imageUrls;
    private List<String> tags;
}
