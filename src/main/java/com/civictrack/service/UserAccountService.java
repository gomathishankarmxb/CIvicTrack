package com.civictrack.service;

import com.civictrack.domain.AppUser;
import com.civictrack.domain.UserRole;
import com.civictrack.exception.ConflictException;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.UserRepository;
import com.civictrack.web.form.AccountForm;
import com.civictrack.web.form.RegisterForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAccountService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser registerCitizen(RegisterForm form) {
        if (!form.password().equals(form.confirmPassword()))
            throw new InvalidWorkflowException("Passwords do not match.");
        if (users.existsByEmailIgnoreCase(form.email()))
            throw new ConflictException("An account with that email already exists.");
        return users.save(new AppUser(form.email(), passwordEncoder.encode(form.password()), form.fullName().trim(),
                form.phone() == null ? null : form.phone().trim(), UserRole.CITIZEN));
    }

    @Transactional
    public AppUser createByAdmin(AccountForm form) {
        if (form.role() == UserRole.ADMIN) throw new InvalidWorkflowException("Additional administrator creation is disabled in this demo.");
        if (users.existsByEmailIgnoreCase(form.email()))
            throw new ConflictException("An account with that email already exists.");
        return users.save(new AppUser(form.email(), passwordEncoder.encode(form.password()), form.fullName().trim(),
                form.phone() == null ? null : form.phone().trim(), form.role()));
    }

    public List<AppUser> allAccounts() { return users.findAll(); }
    public List<AppUser> availableWorkers() { return users.findByRoleAndEnabledTrueOrderByFullNameAsc(UserRole.WORKER); }
    public long workerCount() { return users.countByRoleAndEnabledTrue(UserRole.WORKER); }
    public long registeredWorkerCount() { return users.countByRole(UserRole.WORKER); }

    @Transactional
    public void setEnabled(long id, boolean enabled) {
        AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("Account not found."));
        if (user.getRole() == UserRole.ADMIN) throw new InvalidWorkflowException("Administrator accounts cannot be disabled here.");
        user.setEnabled(enabled);
    }
}
