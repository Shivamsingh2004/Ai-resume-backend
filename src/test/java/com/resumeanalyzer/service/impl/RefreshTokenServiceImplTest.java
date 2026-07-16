package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.entity.RefreshToken;
import com.resumeanalyzer.exception.InvalidTokenException;
import com.resumeanalyzer.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceImplTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private RefreshTokenServiceImpl refreshTokenService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshExpirationSeconds", 604800L);
    }

    @Nested
    @DisplayName("Create Refresh Token")
    class CreateTests {

        @Test
        @DisplayName("Should create a new refresh token for a user")
        void createRefreshToken_shouldPersistAndReturnToken() {
            when(refreshTokenRepository.findByUserIdAndRevokedFalse("user-1"))
                    .thenReturn(Optional.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            RefreshToken result = refreshTokenService.createRefreshToken("user-1", "test@email.com");

            assertNotNull(result);
            assertNotNull(result.getToken());
            assertEquals("user-1", result.getUserId());
            assertEquals("test@email.com", result.getUserEmail());
            assertFalse(result.isRevoked());
            verify(refreshTokenRepository).save(any(RefreshToken.class));
        }
    }

    @Nested
    @DisplayName("Verify and Rotate")
    class VerifyAndRotateTests {

        @Test
        @DisplayName("Should rotate a valid refresh token and return a new one")
        void verifyAndRotate_withValidToken_shouldRevokeOldAndIssueNew() {
            RefreshToken existing = RefreshToken.builder()
                    .token("old-token")
                    .userId("user-1")
                    .userEmail("test@email.com")
                    .expiryDate(Instant.now().plusSeconds(3600))
                    .revoked(false)
                    .build();

            when(refreshTokenRepository.findByToken("old-token"))
                    .thenReturn(Optional.of(existing));
            when(refreshTokenRepository.findByUserIdAndRevokedFalse("user-1"))
                    .thenReturn(Optional.empty());
            when(refreshTokenRepository.save(any(RefreshToken.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            RefreshToken result = refreshTokenService.verifyAndRotate("old-token");

            assertNotNull(result);
            assertNotEquals("old-token", result.getToken());
            assertTrue(existing.isRevoked());
        }

        @Test
        @DisplayName("Should throw when token is already revoked")
        void verifyAndRotate_withRevokedToken_shouldThrow() {
            RefreshToken revoked = RefreshToken.builder()
                    .token("revoked-token")
                    .userId("user-1")
                    .userEmail("test@email.com")
                    .expiryDate(Instant.now().plusSeconds(3600))
                    .revoked(true)
                    .build();

            when(refreshTokenRepository.findByToken("revoked-token"))
                    .thenReturn(Optional.of(revoked));
            when(refreshTokenRepository.findByUserIdAndRevokedFalse("user-1"))
                    .thenReturn(Optional.empty());

            assertThrows(InvalidTokenException.class,
                    () -> refreshTokenService.verifyAndRotate("revoked-token"));
        }

        @Test
        @DisplayName("Should throw when token is expired")
        void verifyAndRotate_withExpiredToken_shouldThrow() {
            RefreshToken expired = RefreshToken.builder()
                    .token("expired-token")
                    .userId("user-1")
                    .userEmail("test@email.com")
                    .expiryDate(Instant.now().minusSeconds(3600))
                    .revoked(false)
                    .build();

            when(refreshTokenRepository.findByToken("expired-token"))
                    .thenReturn(Optional.of(expired));

            assertThrows(InvalidTokenException.class,
                    () -> refreshTokenService.verifyAndRotate("expired-token"));
        }

        @Test
        @DisplayName("Should throw when token does not exist")
        void verifyAndRotate_withNonExistentToken_shouldThrow() {
            when(refreshTokenRepository.findByToken("ghost-token"))
                    .thenReturn(Optional.empty());

            assertThrows(InvalidTokenException.class,
                    () -> refreshTokenService.verifyAndRotate("ghost-token"));
        }
    }
}
