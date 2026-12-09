package com.civictrack.repository;

import com.civictrack.domain.AppUser;
import com.civictrack.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    @Query("select u.id as id, u.email as email, u.passwordHash as passwordHash, u.fullName as fullName, u.role as role, u.enabled as enabled from AppUser u where lower(u.email) = lower(:email)")
    Optional<UserCredentialView> findCredentialByEmail(@Param("email") String email);
    boolean existsByEmailIgnoreCase(String email);
    List<AppUser> findByRoleOrderByFullNameAsc(UserRole role);
    List<AppUser> findByRoleAndEnabledTrueOrderByFullNameAsc(UserRole role);
    long countByRoleAndEnabledTrue(UserRole role);
    long countByRole(UserRole role);
}
