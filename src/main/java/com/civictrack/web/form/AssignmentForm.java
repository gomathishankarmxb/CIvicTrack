package com.civictrack.web.form;

import com.civictrack.domain.ComplaintSeverity;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AssignmentForm(
        @NotNull Long workerId,
        Long assetId,
        @NotNull ComplaintSeverity priority,
        @Size(max = 1000) String instructions,
        @NotNull @FutureOrPresent LocalDate dueDate) { }
