package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;

    @InjectMocks private ProductService productService;

    @Test
    void getAllAsDTO_mapsAll() {
        Product p = new Product(); p.setId("1"); p.setTitle("T"); p.setPrice(10.0); p.setStock(5); p.setRating(4.5);
        when(productRepository.findAll()).thenReturn(List.of(p));

        List<ProductDTO> dtos = productService.getAllAsDTO();
        assertEquals(1, dtos.size());
        assertEquals("T", dtos.get(0).getTitle());
    }

    @Test
    void getByCategory_allWhenNullOrAll() {
        when(productRepository.findAll()).thenReturn(List.of());
        var res = productService.getByCategory(null);
        assertTrue(res.isEmpty());
    }

    @Test
    void decrementStock_updatesStockOrThrows() {
        Product p = new Product(); p.setId("p"); p.setStock(5);
        when(productRepository.findById("p")).thenReturn(Optional.of(p));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var updated = productService.decrementStock("p", 3);
        assertEquals(2, updated.getStock());

        when(productRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> productService.decrementStock("missing", 1));
    }
}
