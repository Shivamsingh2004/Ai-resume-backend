package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.AdminDashboardDto;
import com.resumeanalyzer.dto.UserDto;

import java.util.List;

public interface AdminService {

    AdminDashboardDto getDashboard();

    List<UserDto> getAllUsers();

    void deleteUser(String userId);

    void deactivateUser(String userId);

    void activateUser(String userId);
}
