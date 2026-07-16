package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.AuthResponseDto;
import com.resumeanalyzer.entity.RefreshToken;
import com.resumeanalyzer.entity.Role;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.DuplicateResourceException;
import com.resumeanalyzer.exception.ValidationException;
import com.resumeanalyzer.mapper.UserMapper;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.request.ChangePasswordRequest;
import com.resumeanalyzer.request.LoginRequest;
import com.resumeanalyzer.request.RegisterRequest;
import com.resumeanalyzer.security.jwt.JwtTokenProvider;
import com.resumeanalyzer.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private RefreshTokenService refreshTokenService;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private RefreshToken testRefreshToken;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .password("encodedPassword")
                .role(Role.ROLE_USER)
                .build();
        testUser.setId("user-123");

        testRefreshToken = RefreshToken.builder()
                .token("refresh-token-value")
                .userId("user-123")
                .userEmail("john@example.com")
                .expiryDate(Instant.now().plusSeconds(604800))
                .revoked(false)
                .build();
    }

    @Nested
    @DisplayName("Registration")
    class RegistrationTests {

        @Test
        @DisplayName("Should register a new user and return auth tokens")
        void register_withValidRequest_shouldCreateUserAndReturnTokens() {
            RegisterRequest request = RegisterRequest.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .email("john@example.com")
                    .password("Str0ngPass!")
                    .build();

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(jwtTokenProvider.generateTokenFromEmail(anyString())).thenReturn("jwt-token");
            when(jwtTokenProvider.getAccessTokenExpirationSeconds()).thenReturn(3600L);
            when(refreshTokenService.createRefreshToken(anyString(), anyString()))
                    .thenReturn(testRefreshToken);
            when(userMapper.toDto(any(User.class))).thenReturn(null);

            AuthResponseDto response = authService.register(request);

            assertNotNull(response);
            assertEquals("jwt-token", response.getAccessToken());
            assertEquals("refresh-token-value", response.getRefreshToken());
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Should reject registration with duplicate email")
        void register_withExistingEmail_shouldThrowDuplicateResource() {
            RegisterRequest request = RegisterRequest.builder()
                    .email("existing@example.com")
                    .build();

            when(userRepository.existsByEmail(anyString())).thenReturn(true);

            assertThrows(DuplicateResourceException.class, () -> authService.register(request));
            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Login")
    class LoginTests {

        @Test
        @DisplayName("Should authenticate and return tokens on valid credentials")
        void login_withValidCredentials_shouldReturnAuthResponse() {
            LoginRequest request = LoginRequest.builder()
                    .email("john@example.com")
                    .password("Str0ngPass!")
                    .build();

            Authentication mockAuth = mock(Authentication.class);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(mockAuth);
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");
            when(jwtTokenProvider.getAccessTokenExpirationSeconds()).thenReturn(3600L);
            when(refreshTokenService.createRefreshToken(anyString(), anyString()))
                    .thenReturn(testRefreshToken);
            when(userMapper.toDto(any(User.class))).thenReturn(null);

            AuthResponseDto response = authService.login(request);

            assertNotNull(response);
            assertEquals("jwt-token", response.getAccessToken());
            verify(authenticationManager).authenticate(any());
        }
    }

    @Nested
    @DisplayName("Change Password")
    class ChangePasswordTests {

        @Test
        @DisplayName("Should change password when current password is correct")
        void changePassword_withCorrectCurrentPassword_shouldSucceed() {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .currentPassword("OldPass123!")
                    .newPassword("NewPass456!")
                    .confirmPassword("NewPass456!")
                    .build();

            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("OldPass123!", "encodedPassword")).thenReturn(true);
            when(passwordEncoder.matches("NewPass456!", "encodedPassword")).thenReturn(false);
            when(passwordEncoder.encode("NewPass456!")).thenReturn("newEncodedPassword");

            assertDoesNotThrow(() -> authService.changePassword("john@example.com", request));
            verify(userRepository).save(any(User.class));
            verify(refreshTokenService).revokeByUserId("user-123");
        }

        @Test
        @DisplayName("Should reject when new password and confirmation do not match")
        void changePassword_withMismatchedConfirmation_shouldThrow() {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .currentPassword("OldPass123!")
                    .newPassword("NewPass456!")
                    .confirmPassword("DifferentPass!")
                    .build();

            assertThrows(ValidationException.class,
                    () -> authService.changePassword("john@example.com", request));
        }

        @Test
        @DisplayName("Should reject when current password is incorrect")
        void changePassword_withWrongCurrentPassword_shouldThrow() {
            ChangePasswordRequest request = ChangePasswordRequest.builder()
                    .currentPassword("WrongPass!")
                    .newPassword("NewPass456!")
                    .confirmPassword("NewPass456!")
                    .build();

            when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("WrongPass!", "encodedPassword")).thenReturn(false);

            assertThrows(ValidationException.class,
                    () -> authService.changePassword("john@example.com", request));
        }
    }

    @Nested
    @DisplayName("Logout")
    class LogoutTests {

        @Test
        @DisplayName("Should revoke refresh token on logout")
        void logout_shouldRevokeToken() {
            authService.logout("some-refresh-token");
            verify(refreshTokenService).revokeByToken("some-refresh-token");
        }
    }
}
