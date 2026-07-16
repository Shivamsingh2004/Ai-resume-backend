package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.AuthResponseDto;
import com.resumeanalyzer.dto.TokenRefreshResponseDto;
import com.resumeanalyzer.request.ChangePasswordRequest;
import com.resumeanalyzer.request.ForgotPasswordRequest;
import com.resumeanalyzer.request.LoginRequest;
import com.resumeanalyzer.request.RegisterRequest;
import com.resumeanalyzer.request.ResetPasswordRequest;
import com.resumeanalyzer.request.TokenRefreshRequest;

public interface AuthService {

    AuthResponseDto register(RegisterRequest request);

    AuthResponseDto login(LoginRequest request);

    void logout(String refreshToken);

    TokenRefreshResponseDto refreshToken(TokenRefreshRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(String userEmail, ChangePasswordRequest request);
}
