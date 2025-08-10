package com.example.bankcards.service;

import com.example.bankcards.dto.responses.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.RoleAlreadyAssignedException;
import com.example.bankcards.exception.SelfRoleChangeException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User currentUser;
    private User targetUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setRole(Role.ROLE_ADMIN);

        targetUser = new User();
        targetUser.setId(2L);
        targetUser.setRole(Role.ROLE_USER);
    }

    @Test
    @DisplayName("Должен вернуть UserResponseDto по ID, если пользователь существует")
    void shouldReturnUserResponseDtoWhenUserExists() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(targetUser));

        Optional<UserResponseDto> result = userService.getById(2L);

        assertTrue(result.isPresent());
        assertEquals(targetUser.getId(), result.get().getId());
        verify(userRepository).findById(2L);
    }

    @Test
    @DisplayName("Должен вернуть список всех пользователей")
    void shouldReturnAllUsers() {
        List<User> users = List.of(targetUser);
        when(userRepository.findAll()).thenReturn(users);

        List<UserResponseDto> result = userService.getAllUsers();

        assertFalse(result.isEmpty());
        assertEquals(users.size(), result.size());
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Должен успешно изменить роль пользователя")
    void shouldChangeUserRoleSuccessfully() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(targetUser));
        doAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertEquals(Role.ROLE_ADMIN, savedUser.getRole());
            return null;
        }).when(userRepository).save(any(User.class));

        userService.changeUserRole(2L, Role.ROLE_ADMIN, currentUser);

        verify(userRepository).save(targetUser);
    }

    @Test
    @DisplayName("Должен выбросить SelfRoleChangeException при попытке изменить свою роль на неадминскую")
    void shouldThrowSelfRoleChangeExceptionWhenUserChangesOwnRoleToNonAdmin() {
        currentUser.setRole(Role.ROLE_ADMIN);
        targetUser.setId(currentUser.getId());
        when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(targetUser));

        assertThrows(SelfRoleChangeException.class,
                () -> userService.changeUserRole(currentUser.getId(), Role.ROLE_USER, currentUser));
    }

    @Test
    @DisplayName("Должен выбросить RoleAlreadyAssignedException если новая роль совпадает с текущей")
    void shouldThrowRoleAlreadyAssignedExceptionWhenRoleIsSame() {
        targetUser.setRole(Role.ROLE_USER);
        when(userRepository.findById(2L)).thenReturn(Optional.of(targetUser));

        assertThrows(RoleAlreadyAssignedException.class,
                () -> userService.changeUserRole(2L, Role.ROLE_USER, currentUser));
    }

    @Test
    @DisplayName("Должен выбросить NotFoundException если пользователь не найден")
    void shouldThrowNotFoundExceptionWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> userService.changeUserRole(99L, Role.ROLE_ADMIN, currentUser));
    }
}
