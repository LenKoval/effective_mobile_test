package com.example.bankcards.service.impl;

import com.example.bankcards.dto.responses.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.RoleAlreadyAssignedException;
import com.example.bankcards.exception.SelfRoleChangeException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public Optional<UserResponseDto> getById(Long id) {
        return userRepository.findById(id).map(UserMapper::toDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<UserResponseDto> getAllUsers() {
        return UserMapper.toDtoList(userRepository.findAll());
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void changeUserRole(Long userId, Role newRole, User currentUser) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id " + userId));

        if (targetUser.getId().equals(currentUser.getId()) && newRole != Role.ROLE_ADMIN) {
            throw new SelfRoleChangeException("You cannot change your own role to non-admin.");
        }

        if (targetUser.getRole() == newRole) {
            throw new RoleAlreadyAssignedException("User already has role " + newRole);
        }

        targetUser.setRole(newRole);
        userRepository.save(targetUser);
    }
}
