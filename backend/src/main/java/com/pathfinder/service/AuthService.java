package com.pathfinder.service;

import com.pathfinder.config.AppProperties;
import com.pathfinder.domain.HistoryType;
import com.pathfinder.domain.Role;
import com.pathfinder.dto.AuthDtos.*;
import com.pathfinder.entity.PasswordResetToken;
import com.pathfinder.entity.UserAccount;
import com.pathfinder.exception.ApiException;
import com.pathfinder.repository.PasswordResetTokenRepository;
import com.pathfinder.repository.UserRepository;
import com.pathfinder.security.CustomUserDetailsService;
import com.pathfinder.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordResetTokenRepository resetTokens; private final PasswordEncoder encoder;
    private final AuthenticationManager authentication; private final CustomUserDetailsService details; private final JwtService jwt;
    private final AppProperties properties; private final HistoryService history; private final SecureRandom random = new SecureRandom();
    public AuthService(UserRepository users, PasswordResetTokenRepository resetTokens, PasswordEncoder encoder,
                       AuthenticationManager authentication, CustomUserDetailsService details, JwtService jwt,
                       AppProperties properties, HistoryService history) {
        this.users=users; this.resetTokens=resetTokens; this.encoder=encoder; this.authentication=authentication;
        this.details=details; this.jwt=jwt; this.properties=properties; this.history=history;
    }
    @Transactional public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new ApiException(HttpStatus.CONFLICT, "An account already exists for this email.");
        UserAccount user = new UserAccount(); user.setFullName(request.fullName().trim()); user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password())); user.setRole(Role.LEARNER); users.save(user);
        history.record(user, HistoryType.ACCOUNT_CREATED, "Created PathFinder AI account");
        return response(user);
    }
    public AuthResponse login(LoginRequest request) {
        authentication.authenticate(new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        UserAccount user = users.findByEmailIgnoreCase(request.email()).orElseThrow();
        return response(user);
    }
    @Transactional public ForgotPasswordResponse forgot(ForgotPasswordRequest request) {
        String generic = "If that email is registered, a reset link has been prepared.";
        var user = users.findByEmailIgnoreCase(request.email());
        if (user.isEmpty()) return new ForgotPasswordResponse(generic, null);
        byte[] raw = new byte[32]; random.nextBytes(raw); String token = HexFormat.of().formatHex(raw);
        PasswordResetToken entity = new PasswordResetToken(); entity.setUser(user.get()); entity.setTokenHash(hash(token));
        entity.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES)); resetTokens.save(entity);
        String url = properties.frontendUrl() + "/reset-password?token=" + token;
        return new ForgotPasswordResponse(generic, properties.devMode() ? url : null);
    }
    @Transactional public void reset(ResetPasswordRequest request) {
        PasswordResetToken token = resetTokens.findByTokenHashAndUsedFalse(hash(request.token()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or already used."));
        if (token.getExpiresAt().isBefore(Instant.now())) throw new ApiException(HttpStatus.BAD_REQUEST, "This reset link has expired.");
        token.getUser().setPasswordHash(encoder.encode(request.newPassword())); token.setUsed(true); users.save(token.getUser()); resetTokens.save(token);
    }
    private AuthResponse response(UserAccount user) {
        String token = jwt.generate(details.loadUserByUsername(user.getEmail()));
        return new AuthResponse(token, "Bearer", properties.jwtExpirationMs(), new UserView(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.isOnboardingComplete()));
    }
    private String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception ex) { throw new IllegalStateException("SHA-256 unavailable", ex); }
    }
}
