package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(UUID userId);

    boolean existsByUserIdAndItemsProductId(UUID userId, String productId);

    boolean existsByUserIdAndItemsProductIdAndStatus(UUID userId, String productId, String status);

    boolean existsByItemsProductIdAndStatusNotIn(String productId, List<String> statuses);
}
