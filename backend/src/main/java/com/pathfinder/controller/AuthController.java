package com.pathfinder.controller;

import com.pathfinder.dto.AuthDtos.*;
import com.pathfinder.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth; public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public AuthResponse register(@Valid @RequestBody RegisterRequest request){return auth.register(request);}
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return auth.login(request);}
    @PostMapping("/forgot-password") public ForgotPasswordResponse forgot(@Valid @RequestBody ForgotPasswordRequest request){return auth.forgot(request);}
    @PostMapping("/reset-password") public Map<String,String> reset(@Valid @RequestBody ResetPasswordRequest request){auth.reset(request);return Map.of("message","Password updated successfully.");}
}
