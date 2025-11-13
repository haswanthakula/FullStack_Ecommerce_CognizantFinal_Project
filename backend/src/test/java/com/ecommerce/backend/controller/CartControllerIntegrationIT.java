package com.ecommerce.backend.controller;

import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.CartItemRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.hasSize;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class CartControllerIntegrationIT {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private CartItemRepository cartItemRepository;

    private UUID userId;
    private String productId;

    @BeforeEach
    void setUp() {
        cartItemRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
        productRepository.deleteAllInBatch();

        User user = new User();
        user.setUsername("cartuser");
        user.setEmail("cartuser-" + UUID.randomUUID() + "@example.com");
        user.setPassword("pass");
        User savedUser = userRepository.saveAndFlush(user);
        userId = savedUser.getId();

        Product p = new Product();
        p.setTitle("Prod");
        p.setPrice(9.99);
        p.setThumbnail("img");
        p.setDescription("desc");
        p.setCategory("cat");
        p.setBrand("brand");
        Product saved = productRepository.saveAndFlush(p);
        productId = saved.getId();

        CartItem item = new CartItem();
        item.setUser(savedUser);
        item.setProduct(saved);
        item.setQuantity(1);
        cartItemRepository.saveAndFlush(item);
    }

    @Test
    void getCart_returnsList_whenAuthorized() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/cart", userId)
                        .with(user(userId.toString()).authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void addToCart_addsItem_whenAuthorized() throws Exception {
        cartItemRepository.deleteAll();

        mockMvc.perform(post("/api/users/{userId}/cart/{productId}", userId, productId)
                        .with(user(userId.toString()).authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.quantity").value(1));
    }
}
