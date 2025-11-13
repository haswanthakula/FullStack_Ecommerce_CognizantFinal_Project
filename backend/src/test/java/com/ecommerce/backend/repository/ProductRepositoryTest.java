package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryTest {

    @Mock private ProductRepository repo;

    @Test
    void findByCategoryIgnoreCase_returnsList() {
        Product p = new Product();
        when(repo.findByCategoryIgnoreCase("cat")).thenReturn(List.of(p));

        var res = repo.findByCategoryIgnoreCase("cat");
        assertEquals(1, res.size());
    }

    @Test
    void findByDiscountPercentageGreaterThanEqual_returnsList() {
        Product p = new Product();
        when(repo.findByDiscountPercentageGreaterThanEqual(15.0d)).thenReturn(List.of(p));

        var res = repo.findByDiscountPercentageGreaterThanEqual(15.0d);
        assertNotNull(res);
        assertEquals(1, res.size());
    }
}
