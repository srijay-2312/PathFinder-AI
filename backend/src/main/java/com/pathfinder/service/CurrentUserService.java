package com.pathfinder.service;

import com.pathfinder.entity.UserAccount;
import com.pathfinder.exception.ApiException;
import com.pathfinder.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository users;
    public CurrentUserService(UserRepository users) { this.users = users; }
    public UserAccount require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication is required.");
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User no longer exists."));
    }
}
