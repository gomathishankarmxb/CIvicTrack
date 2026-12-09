package com.civictrack.web;

import com.civictrack.domain.UserRole;
import com.civictrack.service.UserAccountService;
import com.civictrack.web.form.AccountForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {
    private final UserAccountService users;
    public AccountController(UserAccountService users) { this.users = users; }

    @GetMapping("/admin/users")
    public String list(Model model) {
        model.addAttribute("accounts", users.allAccounts());
        if (!model.containsAttribute("form")) model.addAttribute("form", new AccountForm("", "", "", UserRole.WORKER, ""));
        return "admin/users";
    }

    @PostMapping("/admin/users")
    public String create(@Valid @ModelAttribute("form") AccountForm form, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("accounts", users.allAccounts());
            return "admin/users";
        }
        users.createByAdmin(form);
        flash.addFlashAttribute("successMessage", "Account created for " + form.fullName() + ".");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/enabled")
    public String enabled(@PathVariable long id, @RequestParam boolean enabled, RedirectAttributes flash) {
        users.setEnabled(id, enabled);
        flash.addFlashAttribute("successMessage", enabled ? "Account enabled." : "Account disabled.");
        return "redirect:/admin/users";
    }
}
