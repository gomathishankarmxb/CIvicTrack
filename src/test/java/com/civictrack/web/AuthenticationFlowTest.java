package com.civictrack.web;

import com.civictrack.config.SecurityConfig;
import com.civictrack.domain.UserRole;
import com.civictrack.repository.UserCredentialView;
import com.civictrack.repository.UserRepository;
import com.civictrack.service.UserAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthenticationFlowTest {
    @Autowired MockMvc mvc;
    @MockitoBean UserRepository users;
    @MockitoBean UserAccountService accounts;

    @Test
    void validCredentialsAuthenticateThroughTheLoginEndpoint() throws Exception {
        String email = "admin@civictrack.local";
        String password = "CivicTrackDemo!2026";
        UserCredentialView credential = mock(UserCredentialView.class);
        when(credential.getId()).thenReturn(1L);
        when(credential.getEmail()).thenReturn(email);
        when(credential.getPasswordHash()).thenReturn(new BCryptPasswordEncoder(4).encode(password));
        when(credential.getFullName()).thenReturn("CivicTrack Administrator");
        when(credential.getRole()).thenReturn(UserRole.ADMIN);
        when(credential.getEnabled()).thenReturn(true);
        when(users.findCredentialByEmail(email)).thenReturn(Optional.of(credential));

        mvc.perform(post("/login").with(csrf()).param("username", email).param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }
}
