package com.resumeanalyzer.controller;

import com.resumeanalyzer.constant.AppConstants;
import com.resumeanalyzer.dto.UserDto;
import com.resumeanalyzer.response.ApiResponse;
import com.resumeanalyzer.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.USERS_URL)
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile management")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get the profile of the currently authenticated user")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(
            @AuthenticationPrincipal UserDetails principal) {

        UserDto user = userService.getCurrentUser(principal.getUsername());
        return ResponseEntity.ok(ApiResponse.success(user, "Profile retrieved"));
    }

    @PutMapping("/me")
    @Operation(summary = "Update the profile of the currently authenticated user")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody UserDto updateRequest) {

        UserDto updated = userService.updateProfile(principal.getUsername(), updateRequest);
        return ResponseEntity.ok(ApiResponse.success(updated, "Profile updated successfully"));
    }
}
