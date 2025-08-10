package com.example.bankcards.service;

import com.example.bankcards.dto.responses.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<UserResponseDto> getById(Long id);

    List<UserResponseDto> getAllUsers();

    void changeUserRole(Long userId, Role newRole, User currentUser);
}
