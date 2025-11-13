package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ProductCreateRequestDTO;
import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.service.FileService;
import com.ecommerce.backend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock private ProductService productService;
    @Mock private FileService fileService;
    @InjectMocks private ProductController controller;

    @Test
    void getDealProducts_returnsOk() {
        when(productService.getDeals()).thenReturn(List.of(new ProductDTO()));

        ResponseEntity<List<ProductDTO>> res = controller.getDealProducts();

        assertEquals(200, res.getStatusCode().value());
        verify(productService).getDeals();
    }

    @Test
    void createProduct_savesFileAndReturnsCreated() throws Exception {
        MockMultipartFile file = new MockMultipartFile("thumbnail", "img.jpg", "image/jpeg", "data".getBytes());
        when(fileService.save(file)).thenReturn("img.jpg");
        ProductDTO createdDto = new ProductDTO();
        when(productService.createProduct(any(ProductCreateRequestDTO.class), eq("img.jpg"))).thenReturn(createdDto);

        ProductCreateRequestDTO req = new ProductCreateRequestDTO();
        ResponseEntity<?> res = controller.createProduct(req, file);

        assertEquals(201, res.getStatusCode().value());
        verify(fileService).save(file);
        verify(productService).createProduct(any(ProductCreateRequestDTO.class), eq("img.jpg"));
    }
}
