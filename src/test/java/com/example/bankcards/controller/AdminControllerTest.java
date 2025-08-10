package com.example.bankcards.controller;

import com.example.bankcards.controller.config.ControllersConfig;
import com.example.bankcards.dto.requests.ChangeRoleRequestDto;
import com.example.bankcards.dto.responses.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@ContextConfiguration(classes = {ControllersConfig.class})
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsServiceImpl;

    private User currentUser;

    private static String token = "jwt-token-test";

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_ADMIN);
    }

    @Test
    @DisplayName("должен вернуть список пользователей")
    void shouldReturnAllUsers() throws Exception {
        List<UserResponseDto> users = List.of(new UserResponseDto(1L, "user1@gmail.com", Role.ROLE_USER));
        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/v1/admin")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(users.size()))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @DisplayName("должен вернуть пользователя, если найден")
    void shouldReturnUserByIdIfExists() throws Exception {
        UserResponseDto dto = new UserResponseDto(1L, "user@gmail.com", Role.ROLE_USER);
        when(userService.getById(1L)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/admin/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.getId()))
                .andExpect(jsonPath("$.email").value(dto.getEmail()));
    }

    @Test
    @DisplayName("должен вернуть 404 если пользователь не найден")
    void shouldReturnNotFoundIfUserNotFound() throws Exception {
        when(userService.getById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/admin/999")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("должен успешно изменить роль пользователя")
    void shouldUpdateUserRoleSuccessfully() throws Exception {
        ChangeRoleRequestDto requestDto = new ChangeRoleRequestDto();
        requestDto.setNewRole(Role.ROLE_ADMIN);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        doNothing().when(userService).changeUserRole(eq(2L), eq(Role.ROLE_ADMIN), eq(currentUser));

        mockMvc.perform(post("/api/v1/admin/2/role")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newRole\":\"ROLE_ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("User role updated to ROLE_ADMIN")));
    }

    @Test
    @DisplayName("должен вернуть 400 при ошибке валидации или бизнес-логики")
    void shouldReturnBadRequestWhenChangeUserRoleFails() throws Exception {
        ChangeRoleRequestDto requestDto = new ChangeRoleRequestDto();
        requestDto.setNewRole(Role.ROLE_USER);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        doThrow(new IllegalArgumentException("Invalid role change"))
                .when(userService).changeUserRole(eq(2L), eq(Role.ROLE_USER), eq(currentUser));

        mockMvc.perform(post("/api/v1/admin/2/role")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newRole\":\"ROLE_USER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid role change"));
    }
}
