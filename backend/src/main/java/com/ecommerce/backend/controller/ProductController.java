package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.dto.CreateReviewRequestDTO;
import com.ecommerce.backend.dto.ProductCreateRequestDTO;
import com.ecommerce.backend.dto.ProductDetailResponseDTO;
import com.ecommerce.backend.dto.ReviewResponseDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.exception.UnauthorizedActionException;
import com.ecommerce.backend.service.FileService;
import com.ecommerce.backend.service.ProductService;
import lombok.extern.slf4j.Slf4j;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@RestController
@Slf4j
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private FileService fileService;

    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> brands,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minRating,

            @ParameterObject
            @PageableDefault(size = 9, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<ProductDTO> productPage = productService.getAllProductsFiltered(
                pageable, search, brands, categories, minPrice, maxPrice, minRating
        );
        return ResponseEntity.ok(productPage);
    }

    @GetMapping("/deals")
    public ResponseEntity<List<ProductDTO>> getDealProducts() {
        List<ProductDTO> deals = productService.getDeals();
        return ResponseEntity.ok(deals);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductDetails(@PathVariable String id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                userId = UUID.fromString(auth.getName());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid user ID format."));
            }
        }
        ProductDetailResponseDTO dto = productService.getProductDetailsById(id, userId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProduct(
            @RequestPart("productData") ProductCreateRequestDTO productRequest,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnailFile
    ) {
        try {
            String imagePath = thumbnailFile != null ? fileService.save(thumbnailFile) : null;
            ProductDTO created = productService.createProduct(productRequest, imagePath);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("message", "File upload failed."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error creating product: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProduct(
            @PathVariable String id,
            @RequestPart("productData") ProductCreateRequestDTO productRequest,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnailFile
    ) {
        try {
            String newImagePath = thumbnailFile != null ? fileService.save(thumbnailFile) : null;
            ProductDTO updated = productService.updateProduct(id, productRequest, newImagePath);
            return ResponseEntity.ok(updated);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("message", "File upload failed."));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error updating product."));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable String id) {
        Optional<Product> optionalProduct = productService.getById(id);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
        }

        Product product = optionalProduct.get();
        String thumbnailName = product.getThumbnail();

        try {
            productService.delete(id);
            if (thumbnailName != null && !thumbnailName.isBlank()) {
                try {
                    fileService.delete(thumbnailName);
                } catch (IOException e) {
                    log.warn("Failed to delete image: {}", thumbnailName);
                }
            }
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(Map.of("message", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error deleting product."));
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateProductField(@PathVariable String id,
                                                @RequestBody Map<String, Object> updates) {
        Optional<Product> optionalProduct = productService.getById(id);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
        }

        ProductDTO updated = productService.updateProductFields(id, updates);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/decrement")
    public ResponseEntity<?> decrementStock(@PathVariable String id,
                                            @RequestBody Map<String, Integer> body) {
        Integer decrementBy = body.get("decrementBy");
        if (decrementBy == null || decrementBy < 1) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid decrement value"));
        }

        Optional<Product> optionalProduct = productService.getById(id);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Product not found"));
        }

        Product updated = productService.decrementStock(id, decrementBy);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{productId}/reviews")
    public ResponseEntity<?> addReview(@PathVariable String productId,
                                       @RequestBody CreateReviewRequestDTO reviewRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("message", "User must be logged in to post a review."));
        }

        UUID userId;
        try {
            userId = UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid user ID format."));
        }

        try {
            ReviewResponseDTO createdReview = productService.addReviewToProduct(productId, reviewRequest, userId);
            return new ResponseEntity<>(createdReview, HttpStatus.CREATED);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        } catch (UnauthorizedActionException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error adding review."));
        }
    }
}
