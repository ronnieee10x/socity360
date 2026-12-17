package com.society360.service;

import com.society360.dto.request.CreateSocietyUserRequest;
import com.society360.dto.request.UpdateUserStatusRequest;
import com.society360.dto.response.UserDto;

import java.util.List;
import java.util.UUID;

public interface SocietyUserService {
    List<UserDto> getSocietyUsers(String role);
    List<UserDto> getActiveMaintenanceStaff();
    UserDto createSocietyUser(CreateSocietyUserRequest request);
    UserDto updateUserStatus(UUID userId, UpdateUserStatusRequest request);
}
