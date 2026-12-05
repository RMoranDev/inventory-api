package com.inventory.api.controller;

import com.inventory.api.exception.ResourceNotFoundException;
import com.inventory.api.model.dto.request.LoginRequest;
import com.inventory.api.model.dto.response.LoginResponse;
import com.inventory.api.model.entities.User;
import com.inventory.api.repository.UserRepository;
import com.inventory.api.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserDetails details = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByEmail(details.getUsername()).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        return ResponseEntity.ok(new LoginResponse(
                jwtService.generateToken(details), "Bearer",
                user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}
