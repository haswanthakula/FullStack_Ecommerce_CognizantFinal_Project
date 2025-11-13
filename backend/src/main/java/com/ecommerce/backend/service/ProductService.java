package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.dto.CreateReviewRequestDTO;
import com.ecommerce.backend.dto.ProductCreateRequestDTO;
import com.ecommerce.backend.dto.ProductDetailResponseDTO;
import com.ecommerce.backend.dto.ReviewResponseDTO;
import com.ecommerce.backend.dto.SpecificationResponseDTO;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.ProductReview;
import com.ecommerce.backend.entity.ProductSpecifications;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.exception.UnauthorizedActionException;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.ProductReviewRepository;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.specifications.ProductSpecification;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductReviewRepository productReviewRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private com.ecommerce.backend.repository.CartItemRepository cartItemRepository;

    @Autowired
    private com.ecommerce.backend.repository.WishlistItemRepository wishlistRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ProductSpecification productSpecification;

    @Value("${product.image.base-url}")
    private String baseImageUrl;

    public ProductDTO convertToDTO(Product product) {
        if (product == null) return null;

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setTitle(product.getTitle());
        dto.setCategory(product.getCategory());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setRating(product.getRating());
        dto.setAverageRating(product.getRating()); // fallback
        dto.setBrand(product.getBrand());
        dto.setDiscountPercentage(product.getDiscountPercentage());
        dto.setAvailabilityStatus(product.getAvailabilityStatus());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        String thumbnail = product.getThumbnail();
        dto.setThumbnail(thumbnail != null && !thumbnail.isBlank()
                ? (thumbnail.startsWith("http") ? thumbnail : baseImageUrl + thumbnail)
                : null);

        return dto;
    }

    public List<ProductDTO> getAllAsDTO() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("All")) {
            return getAllAsDTO();
        }
        return productRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getDeals() {
        return productRepository.findByDiscountPercentageGreaterThanEqual(15.0)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Page<ProductDTO> getAllProductsFiltered(Pageable pageable,
                                                   String search,
                                                   List<String> brands,
                                                   List<String> categories,
                                                   BigDecimal minPrice,
                                                   BigDecimal maxPrice,
                                                   BigDecimal minRating) {
        Specification<Product> spec = productSpecification.withFilters(search, brands, categories, minPrice, maxPrice, minRating);
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        return productPage.map(this::convertToDTO);
    }

    @Transactional
    public ProductDTO createProduct(ProductCreateRequestDTO dto, String thumbnailPath) {
        String title = dto.getTitle().trim();
        String brand = dto.getBrand().trim();
        String sku = dto.getSku() != null ? dto.getSku().trim() : null;

        boolean exists = productRepository.findAll().stream().anyMatch(p ->
                p.getTitle() != null && p.getTitle().equalsIgnoreCase(title)
                        && p.getBrand() != null && p.getBrand().equalsIgnoreCase(brand)
                        && (sku == null || p.getSpecifications() == null || sku.equalsIgnoreCase(p.getSpecifications().getSku()))
        );
        if (exists) {
            throw new IllegalArgumentException("Duplicate product: a product with same title and brand already exists.");
        }

        Product product = new Product();
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice().doubleValue());
        product.setStock(dto.getStock());
        product.setRating(dto.getAverageRating().doubleValue());
        product.setBrand(dto.getBrand());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage().doubleValue());
        product.setAvailabilityStatus(dto.getAvailabilityStatus());
        product.setThumbnail(thumbnailPath);

        ProductSpecifications specs = new ProductSpecifications();
        specs.setSku(dto.getSku());
        specs.setWeightG(dto.getWeightG());
        specs.setWidthCm(dto.getWidthCm());
        specs.setHeightCm(dto.getHeightCm());
        specs.setDepthCm(dto.getDepthCm());
        specs.setWarrantyInformation(dto.getWarrantyInformation());
        specs.setShippingInformation(dto.getShippingInformation());
        specs.setReturnPolicy(dto.getReturnPolicy());
        specs.setMinOrderQuantity(dto.getMinOrderQuantity());
        specs.setBarcode(dto.getBarcode());
        specs.setQrCodeUrl(dto.getQrCodeUrl());
        specs.setImageUrls(dto.getImageUrls());
        specs.setTags(dto.getTags());
        specs.setProduct(product);

        product.setSpecifications(specs);
        Product saved = productRepository.save(product);
        return convertToDTO(saved);
    }

    @Transactional
    public ProductDTO updateProduct(String id, ProductCreateRequestDTO dto, String newThumbnailPath) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice().doubleValue());
        product.setStock(dto.getStock());
        product.setRating(dto.getAverageRating().doubleValue());
        product.setBrand(dto.getBrand());
        product.setCategory(dto.getCategory());
        product.setDiscountPercentage(dto.getDiscountPercentage().doubleValue());
        product.setAvailabilityStatus(dto.getAvailabilityStatus());

        if (newThumbnailPath != null && !newThumbnailPath.isBlank()) {
            product.setThumbnail(newThumbnailPath);
        }

        ProductSpecifications specs = product.getSpecifications();
        if (specs == null) {
            specs = new ProductSpecifications();
            specs.setProduct(product);
            product.setSpecifications(specs);
        }

        specs.setSku(dto.getSku());
        specs.setWeightG(dto.getWeightG());
        specs.setWidthCm(dto.getWidthCm());
        specs.setHeightCm(dto.getHeightCm());
        specs.setDepthCm(dto.getDepthCm());
        specs.setWarrantyInformation(dto.getWarrantyInformation());
        specs.setShippingInformation(dto.getShippingInformation());
        specs.setReturnPolicy(dto.getReturnPolicy());
        specs.setMinOrderQuantity(dto.getMinOrderQuantity());
        specs.setBarcode(dto.getBarcode());
        specs.setQrCodeUrl(dto.getQrCodeUrl());
        specs.setImageUrls(dto.getImageUrls());
        specs.setTags(dto.getTags());

        Product updated = productRepository.save(product);
        return convertToDTO(updated);
    }

    public void delete(String id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        long cartRefs = 0;
        try {
            cartRefs = cartItemRepository.countByProductId(id);
        } catch (Exception ignored) {}

        long wishRefs = 0;
        try {
            wishRefs = wishlistRepo.countByProductId(id);
        } catch (Exception ignored) {}

        boolean hasActiveOrders = false;
        try {
            hasActiveOrders = orderRepository.existsByItemsProductIdAndStatusNotIn(id, List.of("Cancelled", "Delivered"));
        } catch (Exception ignored) {}

        if (cartRefs > 0) {
            throw new IllegalStateException("Cannot delete product: it exists in " + cartRefs + " user cart(s).");
        }
        if (wishRefs > 0) {
            throw new IllegalStateException("Cannot delete product: it exists in " + wishRefs + " wishlist(s).");
        }
        if (hasActiveOrders) {
            throw new IllegalStateException("Cannot delete product: it is associated with active orders (delivery in process).");
        }

        productRepository.deleteById(id);
    }

    public Optional<Product> getById(String id) {
        return productRepository.findById(id);
    }

    @Transactional
    public ProductDTO updateProductFields(String id, Map<String, Object> updates) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        updates.forEach((field, value) -> {
            try {
                switch (field) {
                    case "title":
                        product.setTitle(value.toString());
                        break;
                    case "description":
                        product.setDescription(value.toString());
                        break;
                    case "price":
                        product.setPrice(Double.parseDouble(value.toString()));
                        break;
                    case "stock":
                        product.setStock(Integer.parseInt(value.toString()));
                        break;
                    case "rating":
                        product.setRating(Double.parseDouble(value.toString()));
                        break;
                    case "brand":
                        product.setBrand(value.toString());
                        break;
                    case "category":
                        product.setCategory(value.toString());
                        break;
                    case "discountPercentage":
                        product.setDiscountPercentage(Double.parseDouble(value.toString()));
                        break;
                    case "availabilityStatus":
                        product.setAvailabilityStatus(value.toString());
                        break;
                    default:
                        break;
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid value for field '" + field + "'");
            }
        });

        Product updated = productRepository.save(product);
        return convertToDTO(updated);
    }


    @Transactional(readOnly = true)
    public ProductDetailResponseDTO getProductDetailsById(String productId, UUID userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        ProductDetailResponseDTO dto = modelMapper.map(product, ProductDetailResponseDTO.class);

        if (product.getSpecifications() != null) {
            SpecificationResponseDTO specDto = modelMapper.map(product.getSpecifications(), SpecificationResponseDTO.class);
            dto.setSpecifications(specDto);
        } else {
            dto.setSpecifications(null);
        }

        List<ReviewResponseDTO> reviewDtos = product.getReviews().stream()
                .map(review -> modelMapper.map(review, ReviewResponseDTO.class))
                .collect(Collectors.toList());
        dto.setReviews(reviewDtos);

        boolean canReview = false;

        if (userId != null) {
            Optional<User> userOpt = userRepository.findById(userId);

            if (userOpt.isPresent()) {
                User user = userOpt.get();

                boolean hasPurchased = orderRepository.existsByUserIdAndItemsProductIdAndStatus(userId, productId, "Delivered");

                boolean hasReviewed = productReviewRepository.existsByProductIdAndReviewerEmail(
                        productId,
                        user.getEmail()
                );

                canReview = hasPurchased && !hasReviewed;
            }
        }

        dto.setCanUserReview(canReview);

        return dto;
    }
    @Transactional
    public ReviewResponseDTO addReviewToProduct(String productId, CreateReviewRequestDTO reviewRequest, UUID userId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));


        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        boolean hasPurchased = orderRepository.existsByUserIdAndItemsProductIdAndStatus(userId, productId, "Delivered");
        if (!hasPurchased) {
            throw new UnauthorizedActionException("User has not received (Delivered) this product and cannot leave a review.");
        }

        boolean alreadyReviewed = productReviewRepository.existsByProductIdAndReviewerEmail(productId, user.getEmail());
        if (alreadyReviewed) {
            throw new IllegalArgumentException("User has already reviewed this product.");
        }

        ProductReview newReview = new ProductReview();
        newReview.setRating(reviewRequest.getRating());
        newReview.setComment(reviewRequest.getComment());
        newReview.setReviewDate(LocalDateTime.now());
        newReview.setReviewerName(user.getFirstName() + " " + user.getLastName());
        newReview.setReviewerEmail(user.getEmail());
        newReview.setProduct(product);

        ProductReview savedReview = productReviewRepository.save(newReview);

        List<ProductReview> allReviews = productReviewRepository.findByProductId(productId);
        double average = allReviews.stream()
                .mapToInt(ProductReview::getRating)
                .average()
                .orElse(0.0);

        product.setRating(average);
        productRepository.save(product);

        return modelMapper.map(savedReview, ReviewResponseDTO.class);
    }
    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product decrementStock(String productId, int decrementBy) {
        Optional<Product> optionalProduct = getById(productId);
        if (optionalProduct.isEmpty()) {
            throw new IllegalArgumentException("Product not found");
        }

        Product product = optionalProduct.get();
        int newStock = Math.max(0, product.getStock() - decrementBy);
        product.setStock(newStock);
        return save(product);
    }

}