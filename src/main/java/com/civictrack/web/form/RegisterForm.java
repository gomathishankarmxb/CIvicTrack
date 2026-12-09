package com.civictrack.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterForm(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 190) String email,
        @Size(max = 30) String phone,
        @NotBlank @Size(min = 10, max = 72) String password,
        @NotBlank String confirmPassword) { }
