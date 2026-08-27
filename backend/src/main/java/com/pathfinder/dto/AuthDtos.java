package com.pathfinder.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(@NotBlank @Size(max=100) String fullName, @NotBlank @Email String email, @NotBlank @Size(min=8,max=72) String password) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthResponse(String accessToken, String tokenType, long expiresInMs, UserView user) {}
    public record UserView(Long id, String fullName, String email, String role, boolean onboardingComplete) {}
    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
    public record ForgotPasswordResponse(String message, String developmentResetUrl) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min=8,max=72) String newPassword) {}
}
