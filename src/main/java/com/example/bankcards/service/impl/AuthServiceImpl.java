package com.example.bankcards.service.impl;

import com.example.bankcards.dto.requests.LoginRequestDto;
import com.example.bankcards.dto.requests.RegisterRequestDto;
import com.example.bankcards.dto.responses.AuthResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.mapper.AuthMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.ClientDetails;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthServiceImpl(UserRepository repository, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {

        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        repository.save(user);

        User savedUser = repository.findByEmail(user.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User with this email not found"));

        return AuthMapper.toAuthResponse(savedUser, jwtUtil);
    }

    public AuthResponseDto login(LoginRequestDto request) {
        User user = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return AuthMapper.toAuthResponse(user, jwtUtil);
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        ClientDetails clientDetails = (ClientDetails) authentication.getPrincipal();

        return clientDetails.getUser();
    }
}
