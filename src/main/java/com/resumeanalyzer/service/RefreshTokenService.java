package com.resumeanalyzer.service;

import com.resumeanalyzer.entity.RefreshToken;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(String userId, String userEmail);

    RefreshToken verifyAndRotate(String token);

    void revokeByUserId(String userId);

    void revokeByToken(String token);
}
