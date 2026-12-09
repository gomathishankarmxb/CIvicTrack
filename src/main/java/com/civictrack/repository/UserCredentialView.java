package com.civictrack.repository;

import com.civictrack.domain.UserRole;

/** Authentication-only projection; the password hash is not exposed by the user entity. */
public interface UserCredentialView {
    Long getId();
    String getEmail();
    String getPasswordHash();
    String getFullName();
    UserRole getRole();
    boolean getEnabled();
}
