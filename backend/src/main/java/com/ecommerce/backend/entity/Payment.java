package com.ecommerce.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore 
    private User user;

    @Column(nullable = false)
    private String cardType; 

    @Column(nullable = false)
    private String cardName; 

    @Column(nullable = false)
    private String cardMasked;

    @Column(nullable = false)
    private String cardLast4;

    @Column(nullable = false)
    private String expiry;
}
