package com.civictrack.web.form;

import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.ComplaintSeverity;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintForm(
        @Size(max = 24) String assetCode,
        @NotNull AssetCategory category,
        @NotBlank @Size(min = 12, max = 1800) String description,
        @NotNull ComplaintSeverity severity,
        @NotBlank @Size(max = 240) String location,
        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude) { }
