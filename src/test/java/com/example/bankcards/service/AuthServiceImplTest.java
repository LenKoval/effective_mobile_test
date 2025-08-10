package com.example.bankcards.service;

import com.example.bankcards.dto.requests.LoginRequestDto;
import com.example.bankcards.dto.requests.RegisterRequestDto;
import com.example.bankcards.dto.responses.AuthResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.AuthServiceImpl;
import com.example.bankcards.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("должен выбросить исключение, если пользователь с таким email уже существует")
    void shouldThrowUserAlreadyExistsExceptionWhenUserWithEmailExists() {
        RegisterRequestDto request = new RegisterRequestDto("test@mail.com", "pass", Role.ROLE_USER);
        when(repository.findByEmail(request.getEmail())).thenReturn(Optional.of(new User()));

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("должен вернуть корректный дто, если регистрация прошла успешно")
    void shouldReturnAuthResponseWhenRegisterNewUser() {
        RegisterRequestDto request = new RegisterRequestDto("test@mail.com", "pass", Role.ROLE_USER);

        when(repository.findByEmail(request.getEmail()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new User()));
        when(encoder.encode(request.getPassword())).thenReturn("encoded");
        when(jwtUtil.generateJwtToken(any())).thenReturn("jwt-token");

        User savedUser = new User();
        savedUser.setEmail(request.getEmail());
        savedUser.setPassword("encoded");
        savedUser.setRole(Role.ROLE_USER);

        when(repository.save(any(User.class))).thenReturn(savedUser);

        AuthResponseDto response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("должен выбросить исключение, если пользователь не найден")
    void shouldThrowBadCredentialsExceptionWhenUserNotFoundOnLogin() {
        LoginRequestDto request = new LoginRequestDto("test@mail.com", "pass");

        when(repository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("должен выбросить исключение, если пароль некорректный")
    void shouldThrowBadCredentialsExceptionWhenPasswordDoesNotMatch() {
        LoginRequestDto request = new LoginRequestDto("test@mail.com", "wrongPass");

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword("encoded");

        when(repository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(encoder.matches(request.getPassword(), user.getPassword())).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("должен вернуть корретное дто, если аутентификация прошла успешно")
    void shouldReturnAuthResponseWhenLoginWithValidCredentials() {
        LoginRequestDto request = new LoginRequestDto("test@mail.com", "pass");

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword("encoded");

        when(repository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(encoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateJwtToken(any())).thenReturn("jwt-token");

        AuthResponseDto response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
    }
}
