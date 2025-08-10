package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.LoginRequestDto;
import com.example.bankcards.dto.requests.RegisterRequestDto;
import com.example.bankcards.dto.responses.AuthResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Вход и регистрация", description = "Контроллер для манипулирования регистрацией и входом в систему")
public interface OpenApiAuthController {

    @Operation(summary = "Регистрация пользователя", description = "Метод предназначен для регистрации новых пользователей")
    ResponseEntity<AuthResponseDto> register(RegisterRequestDto request);

    @Operation(summary = "Авторизация/аутентификация пользователя", description = "Метод предназначен для проверки зарегестрированных пользователей")
    ResponseEntity<AuthResponseDto> login(LoginRequestDto request);
}
