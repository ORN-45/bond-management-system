package com.bondsystem.controller;

import com.bondsystem.dto.LoginRequest;
import com.bondsystem.dto.LoginResponse;
import com.bondsystem.dto.MessageResponse;
import com.bondsystem.dto.SignupRequest;
import com.bondsystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody SignupRequest signupRequest) {
        String message = authService.register(signupRequest);
        return ResponseEntity.ok(new MessageResponse(message));
    }
}
