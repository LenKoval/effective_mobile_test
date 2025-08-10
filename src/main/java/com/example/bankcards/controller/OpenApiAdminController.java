package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.ChangeRoleRequestDto;
import com.example.bankcards.dto.responses.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Управление пользователями", description = "Контроллер для манипулирования пользователями, доступ осуществляется только администраторам")
public interface OpenApiAdminController {

    @Operation(summary = "Получить список всех пользователей")
    ResponseEntity<List<UserResponseDto>> getAll();

    @Operation(summary = "Получить пользователя по ID")
    ResponseEntity<?> getUserById(Long id);

    @Operation(summary = "Изменить роль пользователя")
    ResponseEntity<?> updateUserRole(Long id, ChangeRoleRequestDto request);
}
