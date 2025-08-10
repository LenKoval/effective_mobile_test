package com.example.bankcards.mapper;

import com.example.bankcards.dto.responses.AuthResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.util.JwtUtil;

public class AuthMapper {

    public static AuthResponseDto toAuthResponse(User user, JwtUtil jwtUtil) {
        String token = jwtUtil.generateJwtToken(user.getEmail());
        return new AuthResponseDto(token);
    }
}
