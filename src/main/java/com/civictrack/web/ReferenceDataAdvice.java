package com.civictrack.web;

import com.civictrack.domain.*;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class ReferenceDataAdvice {
    @ModelAttribute("assetCategories") public AssetCategory[] categories() { return AssetCategory.values(); }
    @ModelAttribute("assetConditions") public AssetCondition[] conditions() { return AssetCondition.values(); }
    @ModelAttribute("complaintStatuses") public ComplaintStatus[] complaintStatuses() { return ComplaintStatus.values(); }
    @ModelAttribute("severities") public ComplaintSeverity[] severities() { return ComplaintSeverity.values(); }
    @ModelAttribute("userRoles") public UserRole[] userRoles() { return new UserRole[]{UserRole.CITIZEN, UserRole.WORKER}; }
}
