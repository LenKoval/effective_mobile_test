package com.example.bankcards.controller;

import com.example.bankcards.controller.config.ControllersConfig;
import com.example.bankcards.dto.requests.LoginRequestDto;
import com.example.bankcards.dto.requests.RegisterRequestDto;
import com.example.bankcards.dto.responses.AuthResponseDto;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@ContextConfiguration(classes = {ControllersConfig.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsServiceImpl;

    private static String token = "jwt-token-test";

    @Test
    @DisplayName("должен успешно зарегистрировать пользователя")
    void shouldRegisterUserSuccessfully() throws Exception {
        RegisterRequestDto requestDto = new RegisterRequestDto();
        requestDto.setEmail("test@gmail.com");
        requestDto.setPassword("password123");
        requestDto.setRole(Role.ROLE_USER);

        AuthResponseDto responseDto = new AuthResponseDto(token);

        when(authService.register(any(RegisterRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "test@gmail.com",
                                  "password": "password123",
                                  "role": "ROLE_USER"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-test"));
    }

    @Test
    @DisplayName("должен успешно провести вход в систему")
    void shouldLoginUserSuccessfully() throws Exception {
        LoginRequestDto requestDto = new LoginRequestDto();
        requestDto.setEmail("test@gmail.com");
        requestDto.setPassword("password123");

        AuthResponseDto responseDto = new AuthResponseDto(token);

        when(authService.login(any(LoginRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "test@gmail.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-test"));
    }

    @Test
    @DisplayName("должен вернуть 400 при ошибке валидации")
    void shouldReturnBadRequestOnInvalidRegisterRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "password": "password123",
                                  "role": "ROLE_USER"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("должен вернуть 400 при ошибке валидации")
    void shouldReturnBadRequestOnInvalidLoginRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "test@gmail.com"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
