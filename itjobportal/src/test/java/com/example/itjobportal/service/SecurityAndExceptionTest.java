package com.example.itjobportal.service;

import com.example.itjobportal.config.CustomJwtAuthenticationConverter;
import com.example.itjobportal.config.SecurityConfig;
import com.example.itjobportal.dto.AuthDTO;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.GlobalExceptionHandler;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityAndExceptionTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JwtService jwtService;

    @Test
    void jwtService_shouldGenerateAndVerifyHs512TokenWithRolesClaim() throws Exception {
        String secret = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        ReflectionTestUtils.setField(jwtService, "secretkey", secret);

        User employer = User.builder()
                .id(1L)
                .email("hr@corp.com")
                .role(EUserRole.ROLE_EMPLOYER)
                .build();
        when(userRepository.findByEmail("hr@corp.com")).thenReturn(Optional.of(employer));

        String token = jwtService.generateAccessToken(AuthDTO.builder().email("hr@corp.com").build());

        assertNotNull(token);
        assertTrue(jwtService.verifyToken(token));
    }

    @Test
    void customJwtAuthenticationConverter_shouldExtractAuthoritiesFromRolesClaim() {
        CustomJwtAuthenticationConverter converter = new CustomJwtAuthenticationConverter();
        Jwt jwt = new Jwt(
                "tok",
                Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("alg", "HS512"),
                Map.of("sub", "admin@portal.com", "roles", List.of("ROLE_ADMIN"))
        );

        AbstractAuthenticationToken auth = converter.convert(jwt);
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
    }

    @Test
    void resolveAllowedOrigins_shouldKeepLocalhostAndNormalizeConfiguredFrontendUrls() {
        List<String> origins = SecurityConfig.resolveAllowedOrigins(
                "https://it-job-portal-front-end.vercel.app/, https://preview.vercel.app ");
        assertEquals(
                List.of("http://localhost:3000", "https://it-job-portal-front-end.vercel.app", "https://preview.vercel.app"),
                origins
        );
    }

    @Test
    void globalExceptionHandler_shouldReturn413AndResponseStatusJson() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        var uploadResp = handler.handleMaxUploadSize(new MaxUploadSizeExceededException(5_000_000));
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, uploadResp.getStatusCode());
        assertEquals("PAYLOAD_TOO_LARGE", uploadResp.getBody().get("error"));

        var statusResp = handler.handleResponseStatusException(
                new ResponseStatusException(HttpStatus.CONFLICT, "Already unlocked"));
        assertEquals(HttpStatus.CONFLICT, statusResp.getStatusCode());
        assertEquals("Already unlocked", statusResp.getBody().get("message"));
    }
}
