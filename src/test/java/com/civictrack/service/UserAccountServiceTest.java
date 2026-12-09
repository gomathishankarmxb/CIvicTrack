package com.civictrack.service;

import com.civictrack.domain.AppUser;
import com.civictrack.domain.UserRole;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.repository.UserRepository;
import com.civictrack.web.form.RegisterForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;

    @Test
    void registrationCreatesCitizenWithEncodedPassword() {
        when(users.existsByEmailIgnoreCase("resident@example.org")).thenReturn(false);
        when(encoder.encode("LongDemoPassword!1")).thenReturn("$2a$encoded");
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UserAccountService service = new UserAccountService(users, encoder);
        RegisterForm form = new RegisterForm("Sample Resident", "resident@example.org", null,
                "LongDemoPassword!1", "LongDemoPassword!1");

        AppUser saved = service.registerCitizen(form);

        assertEquals(UserRole.CITIZEN, saved.getRole());
        assertEquals("resident@example.org", saved.getEmail());
        assertEquals("$2a$encoded", ReflectionTestUtils.getField(saved, "passwordHash"));
        verify(encoder).encode("LongDemoPassword!1");
    }

    @Test
    void mismatchedPasswordsAreRejected() {
        UserAccountService service = new UserAccountService(users, encoder);
        RegisterForm form = new RegisterForm("Sample Resident", "resident@example.org", null, "FirstPassword!1", "OtherPassword!2");

        assertThrows(InvalidWorkflowException.class, () -> service.registerCitizen(form));
        verifyNoInteractions(users, encoder);
    }
}
