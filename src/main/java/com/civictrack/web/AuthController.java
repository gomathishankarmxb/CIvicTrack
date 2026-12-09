package com.civictrack.web;

import com.civictrack.service.UserAccountService;
import com.civictrack.web.form.RegisterForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserAccountService accounts;
    public AuthController(UserAccountService accounts) { this.accounts = accounts; }

    @GetMapping("/")
    public String home(Authentication authentication) { return authentication == null ? "home" : "redirect:/dashboard"; }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @GetMapping("/register")
    public String register(Model model) {
        if (!model.containsAttribute("form")) model.addAttribute("form", new RegisterForm("", "", "", "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @org.springframework.web.bind.annotation.ModelAttribute("form") RegisterForm form,
                           BindingResult result, RedirectAttributes flash) {
        if (!form.password().equals(form.confirmPassword())) result.rejectValue("confirmPassword", "mismatch", "Passwords do not match.");
        if (result.hasErrors()) return "auth/register";
        accounts.registerCitizen(form);
        flash.addFlashAttribute("successMessage", "Your citizen account is ready. Sign in to report or track an issue.");
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard() { return "redirect:/dashboard/role"; }

    @GetMapping("/dashboard/role")
    public String dashboardByRole(Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return "redirect:/admin/dashboard";
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_WORKER"))) return "redirect:/worker/dashboard";
        return "redirect:/citizen/dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("message", "Your account does not have access to this page.");
        return "error";
    }
}
