package com.example.bankcards.controller;

import com.example.bankcards.dto.requests.ChangeRoleRequestDto;
import com.example.bankcards.dto.responses.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController implements OpenApiAdminController {

    private final UserService userService;
    private final AuthService authService;

    @Autowired
    public AdminController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    @Override
    public ResponseEntity<List<UserResponseDto>> getAll() {
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Override
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/role")
    @Override
    public ResponseEntity<?> updateUserRole(@PathVariable Long id,
                                            @RequestBody @Valid ChangeRoleRequestDto request) {

        User currentUser = authService.getCurrentUser();

        try {
            userService.changeUserRole(id, request.getNewRole(), currentUser);
            return ResponseEntity.ok("User role updated to " + request.getNewRole());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
