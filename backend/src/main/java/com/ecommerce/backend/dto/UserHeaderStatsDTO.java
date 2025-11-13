package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserHeaderStatsDTO {
    private int wishlistCount;
    private int cartCount;
    private int savedCardCount;
}
