package com.civictrack.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProgressForm(@NotBlank @Size(max = 1000) String note) { }
