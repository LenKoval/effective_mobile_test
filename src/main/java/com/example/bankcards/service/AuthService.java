package com.example.bankcards.service;

import com.example.bankcards.dto.requests.LoginRequestDto;
import com.example.bankcards.dto.requests.RegisterRequestDto;
import com.example.bankcards.dto.responses.AuthResponseDto;
import com.example.bankcards.entity.User;

public interface AuthService {

    AuthResponseDto register(RegisterRequestDto request);

    AuthResponseDto login(LoginRequestDto request);

    User getCurrentUser();
}
