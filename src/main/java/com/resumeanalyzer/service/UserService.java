package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.UserDto;

public interface UserService {

    UserDto getCurrentUser(String email);

    UserDto updateProfile(String email, UserDto updateRequest);
}
