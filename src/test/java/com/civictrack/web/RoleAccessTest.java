package com.civictrack.web;

import com.civictrack.config.SecurityConfig;
import com.civictrack.domain.AppUser;
import com.civictrack.domain.UserRole;
import com.civictrack.repository.UserRepository;
import com.civictrack.security.AppUserPrincipal;
import com.civictrack.service.AssetService;
import com.civictrack.service.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(AssetController.class)
@Import(SecurityConfig.class)
class RoleAccessTest {
    @Autowired MockMvc mvc;
    @MockitoBean AssetService assets;
    @MockitoBean CurrentUserService currentUser;
    @MockitoBean UserRepository users;

    @Test
    void administratorCanOpenAssetRegistration() throws Exception {
        mvc.perform(get("/admin/assets/new").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("assets/form"));
    }

    @Test
    void citizenCannotOpenAdministratorAssetRegistration() throws Exception {
        mvc.perform(get("/admin/assets/new").with(user("citizen").roles("CITIZEN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void disabledAccountSessionIsReturnedToLogin() throws Exception {
        AppUser disabledAccount = org.mockito.Mockito.mock(AppUser.class);
        org.mockito.Mockito.when(disabledAccount.isEnabled()).thenReturn(false);
        org.mockito.Mockito.when(users.findById(77L)).thenReturn(Optional.of(disabledAccount));
        AppUserPrincipal principal = new AppUserPrincipal(77L, "resident@example.org", null,
                "Sample Resident", UserRole.CITIZEN, true);

        mvc.perform(get("/dashboard").with(user(principal)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled"));
    }
}
