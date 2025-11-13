package com.ecommerce.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "product_specifications")
@Data
@NoArgsConstructor
public class ProductSpecifications {

    @Id
    @Column(name = "product_id")
    private String id;

    private String sku;
    private Integer weightG;

    @Column(precision = 6, scale = 2)
    private BigDecimal widthCm;

    @Column(precision = 6, scale = 2)
    private BigDecimal heightCm;

    @Column(precision = 6, scale = 2)
    private BigDecimal depthCm;

    private String warrantyInformation;
    private String shippingInformation;
    private String returnPolicy;
    private Integer minOrderQuantity;
    private String barcode;
    private String qrCodeUrl;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> imageUrls;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    private List<String> tags;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "product_id")
    private Product product;

}
