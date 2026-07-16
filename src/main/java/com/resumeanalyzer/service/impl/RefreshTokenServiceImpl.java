package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.entity.RefreshToken;
import com.resumeanalyzer.exception.InvalidTokenException;
import com.resumeanalyzer.repository.RefreshTokenRepository;
import com.resumeanalyzer.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration-seconds}")
    private long refreshExpirationSeconds;

    @Override
    public RefreshToken createRefreshToken(String userId, String userEmail) {
        // Revoke any existing active token for this user before issuing a new one
        revokeByUserId(userId);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userId(userId)
                .userEmail(userEmail)
                .expiryDate(Instant.now().plusSeconds(refreshExpirationSeconds))
                .revoked(false)
                .build();

        RefreshToken saved = refreshTokenRepository.save(refreshToken);
        log.debug("Issued new refresh token for user: {}", userEmail);
        return saved;
    }

    @Override
    public RefreshToken verifyAndRotate(String token) {
        RefreshToken existingToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not found"));

        if (existingToken.isRevoked()) {
            log.warn("Attempted reuse of revoked refresh token for user: {}", existingToken.getUserEmail());
            // Potential token theft — revoke all tokens for this user
            revokeByUserId(existingToken.getUserId());
            throw new InvalidTokenException("Refresh token has been revoked. All sessions terminated for security.");
        }

        if (existingToken.isExpired()) {
            refreshTokenRepository.delete(existingToken);
            throw new InvalidTokenException("Refresh token has expired. Please sign in again.");
        }

        // Rotate: revoke the old token and issue a fresh one
        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        return createRefreshToken(existingToken.getUserId(), existingToken.getUserEmail());
    }

    @Override
    public void revokeByUserId(String userId) {
        refreshTokenRepository.findByUserIdAndRevokedFalse(userId)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                    log.debug("Revoked active refresh token for userId: {}", userId);
                });
    }

    @Override
    public void revokeByToken(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevoked(true);
                    refreshTokenRepository.save(refreshToken);
                    log.debug("Revoked refresh token: {}", token);
                });
    }
}
