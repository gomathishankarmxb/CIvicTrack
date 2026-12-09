package com.civictrack.web.form;

import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.AssetCondition;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AssetForm(
        @NotBlank @Size(max = 120) String name,
        @NotNull AssetCategory category,
        @Size(max = 1200) String description,
        @NotBlank @Size(max = 240) String location,
        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        LocalDate installationDate,
        @NotNull AssetCondition condition) { }
