package com.civictrack.web;

import com.civictrack.domain.*;
import com.civictrack.service.AssetService;
import com.civictrack.service.ComplaintService;
import com.civictrack.service.CurrentUserService;
import com.civictrack.service.UserAccountService;
import com.civictrack.service.WorkOrderService;
import com.civictrack.web.form.AssignmentForm;
import com.civictrack.web.form.ComplaintForm;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class ComplaintController {
    private final ComplaintService complaints;
    private final AssetService assets;
    private final UserAccountService users;
    private final WorkOrderService orders;
    private final CurrentUserService currentUser;

    public ComplaintController(ComplaintService complaints, AssetService assets, UserAccountService users,
                               WorkOrderService orders, CurrentUserService currentUser) {
        this.complaints = complaints;
        this.assets = assets;
        this.users = users;
        this.orders = orders;
        this.currentUser = currentUser;
    }

    @GetMapping("/citizen/complaints")
    public String citizenList(@RequestParam(defaultValue = "0") int page, Authentication authentication, Model model) {
        model.addAttribute("complaintsPage", complaints.forCitizen(currentUser.require(authentication), page));
        return "complaints/citizen-list";
    }

    @GetMapping("/citizen/complaints/new")
    public String newComplaint(@RequestParam(required = false) String assetCode, Model model) {
        model.addAttribute("form", new ComplaintForm(assetCode, AssetCategory.ROAD, "", ComplaintSeverity.MEDIUM, "", null, null));
        model.addAttribute("assets", assets.availableForReporting());
        return "complaints/form";
    }

    @PostMapping("/citizen/complaints")
    public String submit(@Valid @ModelAttribute("form") ComplaintForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo, Authentication authentication,
                         Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("assets", assets.availableForReporting()); return "complaints/form"; }
        var complaint = complaints.submit(form, currentUser.require(authentication), photo);
        flash.addFlashAttribute("successMessage", "Report submitted. Your reference is " + complaint.getComplaintCode() + ".");
        return "redirect:/citizen/complaints/" + complaint.getComplaintCode();
    }

    @GetMapping("/citizen/complaints/{code}")
    public String citizenDetails(@PathVariable String code, Authentication authentication, Model model) {
        model.addAttribute("complaint", complaints.requireForCitizen(code, currentUser.require(authentication)));
        return "complaints/citizen-detail";
    }

    @GetMapping("/admin/complaints")
    public String adminList(@RequestParam(required = false) ComplaintStatus status,
                            @RequestParam(required = false) ComplaintSeverity severity,
                            @RequestParam(required = false) AssetCategory category,
                            @RequestParam(required = false) Long workerId,
                            @RequestParam(required = false) String location,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("complaintsPage", complaints.search(status, severity, category, workerId, location, from, to, page));
        model.addAttribute("workers", users.availableWorkers());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSeverity", severity);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedWorker", workerId);
        model.addAttribute("locationQuery", location);
        model.addAttribute("dateFrom", from);
        model.addAttribute("dateTo", to);
        return "complaints/admin-list";
    }

    @GetMapping("/admin/complaints/{id}")
    public String adminDetails(@PathVariable long id, Model model) {
        var complaint = complaints.requireById(id);
        model.addAttribute("complaint", complaint);
        model.addAttribute("workOrder", java.util.Optional.ofNullable(complaint).flatMap(c -> orders.findForComplaint(c.getId())).orElse(null));
        return "complaints/admin-detail";
    }

    @PostMapping("/admin/complaints/{id}/review")
    public String startReview(@PathVariable long id, Authentication authentication, RedirectAttributes flash) {
        complaints.startVerification(id, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Complaint moved to verification.");
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/admin/complaints/{id}/verify")
    public String verify(@PathVariable long id, Authentication authentication, RedirectAttributes flash) {
        complaints.verify(id, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Complaint verified and ready for assignment.");
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/admin/complaints/{id}/reject")
    public String reject(@PathVariable long id, @RequestParam String reason, Authentication authentication, RedirectAttributes flash) {
        complaints.reject(id, currentUser.require(authentication), reason);
        flash.addFlashAttribute("successMessage", "Complaint rejected with a recorded reason.");
        return "redirect:/admin/complaints/" + id;
    }

    @GetMapping("/admin/complaints/{id}/assign")
    public String assignmentForm(@PathVariable long id, Model model) {
        var complaint = complaints.requireById(id);
        var workers = users.availableWorkers();
        Long workerId = workers.isEmpty() ? null : workers.getFirst().getId();
        model.addAttribute("complaint", complaint);
        model.addAttribute("workers", workers);
        model.addAttribute("assets", assets.availableForReporting());
        model.addAttribute("form", new AssignmentForm(workerId, complaint.getAsset() == null ? null : complaint.getAsset().getId(), complaint.getSeverity(), "", LocalDate.now().plusDays(7)));
        return "maintenance/assign";
    }

    @PostMapping("/admin/complaints/{id}/assign")
    public String assign(@PathVariable long id, @Valid @ModelAttribute("form") AssignmentForm form, BindingResult result,
                         Authentication authentication, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("complaint", complaints.requireById(id));
            model.addAttribute("workers", users.availableWorkers());
            model.addAttribute("assets", assets.availableForReporting());
            return "maintenance/assign";
        }
        var order = orders.assign(id, form, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Work order " + order.getWorkOrderCode() + " is assigned.");
        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/admin/complaints/{id}/close")
    public String close(@PathVariable long id, Authentication authentication, RedirectAttributes flash) {
        orders.closeComplaint(id, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Repair verified and complaint closed.");
        return "redirect:/admin/complaints/" + id;
    }
}
