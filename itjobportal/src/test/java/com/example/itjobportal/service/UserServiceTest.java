package com.example.itjobportal.service;

import com.example.itjobportal.dto.AuthDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.UserDTO;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registerUser_shouldSaveUserAndSendActivationEmailWithConfiguredBackendUrl() {
        ReflectionTestUtils.setField(userService, "backendUrl", "https://api.example.com/");
        UserDTO input = UserDTO.builder()
                .fullName("Nguyen Van A")
                .email("a@example.com")
                .password("plainPass")
                .role(EUserRole.ROLE_CANDIDATE)
                .build();

        when(passwordEncoder.encode("plainPass")).thenReturn("hashedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            u.setIsActive(false);
            u.setPoints(0);
            return u;
        });

        UserDTO created = userService.registerUser(input);

        assertEquals(1L, created.getId());
        assertFalse(created.getIsActive());
        assertEquals(0, created.getPoints());
        assertNull(created.getPassword());
        verify(emailService).sendEmail(
                eq("a@example.com"),
                contains("Xác nhận tài khoản"),
                contains("https://api.example.com/api/v1.0/activate?token=")
        );
    }

    @Test
    void activeUser_shouldActivateOnValidTokenAndReturnFalseOnMissingToken() {
        User user = User.builder().id(1L).email("a@example.com").isActive(false).build();
        when(userRepository.findByActivationToken("valid-token")).thenReturn(Optional.of(user));
        when(userRepository.findByActivationToken("bad-token")).thenReturn(Optional.empty());

        assertTrue(userService.activeUser("valid-token"));
        assertTrue(user.getIsActive());
        verify(userRepository).save(user);

        assertFalse(userService.activeUser("bad-token"));
    }

    @Test
    void isAccountActive_shouldReflectDatabaseState() {
        when(userRepository.findByEmail("active@example.com"))
                .thenReturn(Optional.of(User.builder().isActive(true).build()));
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertTrue(userService.isAccountActive("active@example.com"));
        assertFalse(userService.isAccountActive("missing@example.com"));
    }

    @Test
    void authenticateAndGenerateToke_shouldReturnJwtAndPublicUserOrThrowOnInvalidCredentials() {
        AuthDTO auth = new AuthDTO("u@example.com", "secret", null);
        User user = User.builder()
                .id(5L)
                .fullName("User U")
                .email("u@example.com")
                .role(EUserRole.ROLE_EMPLOYER)
                .points(200)
                .isActive(true)
                .build();

        when(jwtService.generateAccessToken(auth)).thenReturn("jwt-token-xyz");
        when(userRepository.findByEmail("u@example.com")).thenReturn(Optional.of(user));

        Map<String, Object> response = userService.authenticateAndGenerateToke(auth);

        assertEquals("jwt-token-xyz", response.get("token"));
        UserDTO publicUser = (UserDTO) response.get("user");
        assertEquals(200, publicUser.getPoints());
        assertNull(publicUser.getPassword());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad"));
        assertThrows(RuntimeException.class, () -> userService.authenticateAndGenerateToke(auth));
    }

    @Test
    void getMyProfileAndSearchUsers_shouldReturnExpectedResults() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("me@example.com", null, List.of()));
        User me = User.builder().id(9L).email("me@example.com").fullName("Me").role(EUserRole.ROLE_CANDIDATE).build();
        when(userRepository.findByEmail("me@example.com")).thenReturn(Optional.of(me));
        when(userRepository.getUserByNameOrEmail(eq("me"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(me)));

        UserDTO myProfile = userService.getMyProfile();
        PageResponse<UserDTO> page = userService.getUserByNameOrEmail(" me ", 0, 10);

        assertEquals("me@example.com", myProfile.getEmail());
        assertEquals(1, page.getContent().size());
    }
}
