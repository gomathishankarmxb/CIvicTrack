package com.civictrack.service;

import com.civictrack.domain.AppUser;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository users;
    public CurrentUserService(UserRepository users) { this.users = users; }

    public AppUser require(Authentication authentication) {
        return users.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Account no longer exists."));
    }
}
