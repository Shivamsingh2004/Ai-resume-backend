package com.resumeanalyzer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.config.SecurityConfig;
import com.resumeanalyzer.dto.AuthResponseDto;
import com.resumeanalyzer.dto.UserDto;
import com.resumeanalyzer.request.LoginRequest;
import com.resumeanalyzer.request.RegisterRequest;
import com.resumeanalyzer.security.CustomUserDetailsService;
import com.resumeanalyzer.security.RestAccessDeniedHandler;
import com.resumeanalyzer.security.RestAuthenticationEntryPoint;
import com.resumeanalyzer.security.jwt.JwtAuthenticationFilter;
import com.resumeanalyzer.security.jwt.JwtTokenProvider;
import com.resumeanalyzer.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {
                        SecurityConfig.class,
                        JwtAuthenticationFilter.class,
                        RestAuthenticationEntryPoint.class,
                        RestAccessDeniedHandler.class,
                        CustomUserDetailsService.class,
                        JwtTokenProvider.class
                }
        )
)
@Import(AuthControllerTest.TestSecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @TestConfiguration
    static class TestSecurityConfig {

        @Bean
        public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }

        @Bean
        public AuthService authService() {
            return mock(AuthService.class);
        }
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should return 201 with auth response")
    void register_withValidRequest_shouldReturn201() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .password("SecureP@ss1")
                .build();

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .user(UserDto.builder()
                        .id("user-1")
                        .firstName("Jane")
                        .lastName("Doe")
                        .email("jane@example.com")
                        .build())
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                .andExpect(jsonPath("$.data.user.email").value("jane@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should return 400 for missing fields")
    void register_withInvalidRequest_shouldReturn400() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("")
                .email("not-an-email")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 200 with auth response")
    void login_withValidCredentials_shouldReturn200() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("jane@example.com")
                .password("SecureP@ss1")
                .build();

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken("jwt-access")
                .refreshToken("jwt-refresh")
                .tokenType("Bearer")
                .expiresIn(3600)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-access"));
    }
}
