package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.constant.SecurityConstants;
import com.resumeanalyzer.dto.AuthResponseDto;
import com.resumeanalyzer.dto.TokenRefreshResponseDto;
import com.resumeanalyzer.dto.UserDto;
import com.resumeanalyzer.entity.RefreshToken;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.DuplicateResourceException;
import com.resumeanalyzer.exception.InvalidTokenException;
import com.resumeanalyzer.exception.UserNotFoundException;
import com.resumeanalyzer.exception.ValidationException;
import com.resumeanalyzer.mapper.UserMapper;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.request.ChangePasswordRequest;
import com.resumeanalyzer.request.ForgotPasswordRequest;
import com.resumeanalyzer.request.LoginRequest;
import com.resumeanalyzer.request.RegisterRequest;
import com.resumeanalyzer.request.ResetPasswordRequest;
import com.resumeanalyzer.request.TokenRefreshRequest;
import com.resumeanalyzer.security.jwt.JwtTokenProvider;
import com.resumeanalyzer.service.AuthService;
import com.resumeanalyzer.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;

    @Override
    public AuthResponseDto register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getEmail());

        return authenticateAndBuildResponse(savedUser);
    }

    @Override
    public AuthResponseDto login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new UserNotFoundException("email", request.getEmail()));

        String accessToken = jwtTokenProvider.generateToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), user.getEmail());

        log.info("User logged in: {}", user.getEmail());

        return buildAuthResponse(accessToken, refreshToken.getToken(), user);
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeByToken(refreshToken);
        log.info("User logged out, refresh token revoked");
    }

    @Override
    public TokenRefreshResponseDto refreshToken(TokenRefreshRequest request) {
        RefreshToken rotatedToken = refreshTokenService.verifyAndRotate(request.getRefreshToken());

        String newAccessToken = jwtTokenProvider.generateTokenFromEmail(rotatedToken.getUserEmail());

        log.debug("Access token refreshed for user: {}", rotatedToken.getUserEmail());

        return TokenRefreshResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(rotatedToken.getToken())
                .tokenType(SecurityConstants.TOKEN_TYPE)
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationSeconds())
                .build();
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        // Intentionally does not reveal whether the email exists for security
        userRepository.findByEmail(request.getEmail().toLowerCase())
                .ifPresent(user -> {
                    // In a production deployment, an email service would dispatch
                    // a reset link containing a time-limited token.
                    log.info("Password reset requested for: {}", user.getEmail());
                });
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        validatePasswordConfirmation(request.getNewPassword(), request.getConfirmPassword());

        // In production this token would be validated against a stored reset record.
        // For now, the structure is in place for future integration with an email service.
        throw new InvalidTokenException("Password reset via email is not yet configured. Please contact support.");
    }

    @Override
    public void changePassword(String userEmail, ChangePasswordRequest request) {
        validatePasswordConfirmation(request.getNewPassword(), request.getConfirmPassword());

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("email", userEmail));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ValidationException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Invalidate all refresh tokens so the user must re-authenticate everywhere
        refreshTokenService.revokeByUserId(user.getId());
        log.info("Password changed for user: {}", userEmail);
    }

    // ── Private helpers ──────────────────────────────────────────

    private AuthResponseDto authenticateAndBuildResponse(User user) {
        String accessToken = jwtTokenProvider.generateTokenFromEmail(user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), user.getEmail());
        return buildAuthResponse(accessToken, refreshToken.getToken(), user);
    }

    private AuthResponseDto buildAuthResponse(String accessToken, String refreshToken, User user) {
        UserDto userDto = userMapper.toDto(user);

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(SecurityConstants.TOKEN_TYPE)
                .expiresIn(jwtTokenProvider.getAccessTokenExpirationSeconds())
                .user(userDto)
                .build();
    }

    private void validatePasswordConfirmation(String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException("Password and confirmation do not match");
        }
    }
}
