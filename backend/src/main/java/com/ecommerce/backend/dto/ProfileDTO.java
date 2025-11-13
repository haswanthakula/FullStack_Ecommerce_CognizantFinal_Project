package com.ecommerce.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String password;
    private List<AddressDTO> addresses;
    private List<PaymentDTO> payments;

    private String role;
    private List<OrderDTO> orders;
    private List<WishlistDTO> wishlist;

}
