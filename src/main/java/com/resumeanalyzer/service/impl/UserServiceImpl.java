package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.UserDto;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.UserNotFoundException;
import com.resumeanalyzer.mapper.UserMapper;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserDto getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("email", email));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateProfile(String email, UserDto updateRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("email", email));

        if (updateRequest.getFirstName() != null && !updateRequest.getFirstName().isBlank()) {
            user.setFirstName(updateRequest.getFirstName());
        }
        if (updateRequest.getLastName() != null && !updateRequest.getLastName().isBlank()) {
            user.setLastName(updateRequest.getLastName());
        }
        if (updateRequest.getProfileImage() != null) {
            user.setProfileImage(updateRequest.getProfileImage());
        }

        User saved = userRepository.save(user);
        log.info("Profile updated for user: {}", email);
        return userMapper.toDto(saved);
    }
}
