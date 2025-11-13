package com.ecommerce.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewResponseDTO {

    private Long reviewId;
    private int rating;
    private String comment;
    private LocalDateTime reviewDate;
    private String reviewerName;
}
