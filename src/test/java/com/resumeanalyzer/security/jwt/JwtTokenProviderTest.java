package com.resumeanalyzer.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;
    private String base64Secret;

    @BeforeEach
    void setUp() {
        var key = Jwts.SIG.HS256.key().build();
        base64Secret = Encoders.BASE64.encode(key.getEncoded());
        tokenProvider = new JwtTokenProvider(base64Secret, 3600);
    }

    @Test
    @DisplayName("Should generate a valid JWT token from authentication")
    void generateToken_withValidAuthentication_shouldReturnToken() {
        Authentication auth = createAuthentication("test@example.com");

        String token = tokenProvider.generateToken(auth);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Should extract email from a valid token")
    void extractEmail_withValidToken_shouldReturnEmail() {
        String email = "user@test.com";
        String token = tokenProvider.generateTokenFromEmail(email);

        String extractedEmail = tokenProvider.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    @DisplayName("Should validate a legitimate token against matching user details")
    void isTokenValid_withMatchingUser_shouldReturnTrue() {
        String email = "valid@test.com";
        String token = tokenProvider.generateTokenFromEmail(email);
        UserDetails userDetails = buildUserDetails(email);

        assertTrue(tokenProvider.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("Should reject a token when the email does not match")
    void isTokenValid_withMismatchedUser_shouldReturnFalse() {
        String token = tokenProvider.generateTokenFromEmail("alice@test.com");
        UserDetails userDetails = buildUserDetails("bob@test.com");

        assertFalse(tokenProvider.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("Should reject an expired token")
    void isTokenValid_withExpiredToken_shouldReturnFalse() {
        // Create a provider with 0 seconds expiration
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider(base64Secret, 0);
        String email = "expired@test.com";
        String token = shortLivedProvider.generateTokenFromEmail(email);
        UserDetails userDetails = buildUserDetails(email);

        assertFalse(shortLivedProvider.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("Should report correct expiration value")
    void getAccessTokenExpirationSeconds_shouldReturnConfiguredValue() {
        assertEquals(3600, tokenProvider.getAccessTokenExpirationSeconds());
    }

    private Authentication createAuthentication(String email) {
        UserDetails userDetails = buildUserDetails(email);
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    private UserDetails buildUserDetails(String email) {
        return new User(email, "password", List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
