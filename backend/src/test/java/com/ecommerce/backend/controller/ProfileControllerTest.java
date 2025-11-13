package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ProfileDTO;
import com.ecommerce.backend.dto.UserHeaderStatsDTO;
import com.ecommerce.backend.service.ProfileService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock private ProfileService profileService;
    @Mock private HttpServletRequest request;
    @Mock private Claims claims;

    @InjectMocks private ProfileController controller;

    @Test
    void getProfile_callsService() {
        UUID userId = UUID.randomUUID();
        when(request.getAttribute("claims")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(profileService.getProfile(userId)).thenReturn(new ProfileDTO());

        ResponseEntity<ProfileDTO> res = controller.getProfile(request);
        assertEquals(200, res.getStatusCode().value());
    }

    @Test
    void getHeaderStats_callsService() {
        UUID userId = UUID.randomUUID();
        when(request.getAttribute("claims")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(profileService.getHeaderStats(userId)).thenReturn(new UserHeaderStatsDTO(1,2,3));

        var res = controller.getHeaderStats(request);
        assertEquals(200, res.getStatusCode().value());
    }
}
