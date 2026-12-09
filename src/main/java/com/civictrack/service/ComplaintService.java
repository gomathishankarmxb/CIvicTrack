package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.ComplaintRepository;
import com.civictrack.web.form.ComplaintForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class ComplaintService {
    private final ComplaintRepository complaints;
    private final AssetRepository assets;
    private final FileStorageService storage;

    public ComplaintService(ComplaintRepository complaints, AssetRepository assets, FileStorageService storage) {
        this.complaints = complaints;
        this.assets = assets;
        this.storage = storage;
    }

    @Transactional
    public Complaint submit(ComplaintForm form, AppUser reporter, MultipartFile photo) {
        if ((form.latitude() == null) != (form.longitude() == null))
            throw new InvalidWorkflowException("Enter both coordinates, or leave both blank.");
        String description = form.description() == null ? "" : form.description().trim();
        if (description.length() < 12)
            throw new InvalidWorkflowException("Describe the issue in at least 12 characters.");
        Complaint complaint = new Complaint();
        complaint.setComplaintCode(generateCode());
        complaint.setReporter(reporter);
        complaint.setCategory(form.category());
        complaint.setDescription(description);
        complaint.setSeverity(form.severity());
        complaint.setLocation(form.location().trim());
        complaint.setLatitude(form.latitude());
        complaint.setLongitude(form.longitude());
        if (form.assetCode() != null && !form.assetCode().isBlank()) {
            Asset asset = assets.findByAssetCodeIgnoreCaseAndArchivedFalse(form.assetCode().trim())
                    .orElseThrow(() -> new InvalidWorkflowException("Select an active asset from the list."));
            if (asset.getCondition() == AssetCondition.DECOMMISSIONED)
                throw new InvalidWorkflowException("Reports cannot be linked to a decommissioned asset.");
            complaint.setAsset(asset);
        }
        if (photo != null && !photo.isEmpty()) complaint.setPhotoFileName(storage.storeImage(photo));
        complaint.setStatus(ComplaintStatus.REPORTED);
        complaint.addHistory(new ComplaintStatusHistory(null, ComplaintStatus.REPORTED, reporter, "Complaint submitted."));
        return complaints.save(complaint);
    }

    @Transactional(readOnly = true)
    public Page<Complaint> forCitizen(AppUser citizen, int page) {
        return complaints.findByReporterOrderByCreatedAtDesc(citizen, PageRequest.of(Math.max(0, page), 10));
    }
    @Transactional(readOnly = true)
    public java.util.List<Complaint> forCitizen(AppUser citizen) { return complaints.findByReporterOrderByCreatedAtDesc(citizen); }
    @Transactional(readOnly = true)
    public Complaint requireForCitizen(String code, AppUser citizen) {
        Complaint item = requireByCode(code);
        if (!item.getReporter().getId().equals(citizen.getId())) throw new NotFoundException("Complaint not found.");
        return item;
    }
    @Transactional(readOnly = true)
    public Complaint requireByCode(String code) { return complaints.findByComplaintCodeIgnoreCase(code)
            .orElseThrow(() -> new NotFoundException("Complaint not found.")); }
    @Transactional(readOnly = true)
    public Complaint requireById(long id) { return complaints.findById(id)
            .orElseThrow(() -> new NotFoundException("Complaint not found.")); }
    @Transactional(readOnly = true)
    public Page<Complaint> search(ComplaintStatus status, ComplaintSeverity severity, AssetCategory category,
                                  Long workerId, String location, LocalDate from, LocalDate to, int page) {
        LocalDateTime start = from == null ? null : from.atStartOfDay();
        LocalDateTime end = to == null ? null : to.plusDays(1).atStartOfDay();
        Pageable pageable = PageRequest.of(Math.max(0, page), 15, Sort.by(Sort.Direction.DESC, "createdAt"));
        return complaints.search(status, severity, category, workerId, start, end,
                location == null || location.isBlank() ? null : location.trim(), pageable);
    }

    @Transactional
    public void startVerification(long id, AppUser admin) {
        Complaint complaint = requireById(id);
        transition(complaint, ComplaintStatus.REPORTED, ComplaintStatus.UNDER_VERIFICATION, admin, "Review started.");
    }
    @Transactional
    public void verify(long id, AppUser admin) {
        Complaint complaint = requireById(id);
        if (complaint.getStatus() != ComplaintStatus.REPORTED && complaint.getStatus() != ComplaintStatus.UNDER_VERIFICATION)
            throw new InvalidWorkflowException("Only new or under-review complaints can be verified.");
        transition(complaint, complaint.getStatus(), ComplaintStatus.VERIFIED, admin, "Complaint verified by an administrator.");
    }
    @Transactional
    public void reject(long id, AppUser admin, String reason) {
        Complaint complaint = requireById(id);
        if (reason == null || reason.isBlank()) throw new InvalidWorkflowException("Enter a reason before rejecting a complaint.");
        if (complaint.getStatus() != ComplaintStatus.REPORTED && complaint.getStatus() != ComplaintStatus.UNDER_VERIFICATION)
            throw new InvalidWorkflowException("This complaint can no longer be rejected.");
        transition(complaint, complaint.getStatus(), ComplaintStatus.REJECTED, admin, reason.trim());
    }

    @Transactional
    public void closeResolved(Complaint complaint, AppUser admin) {
        transition(complaint, ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, admin, "Completed work verified and complaint closed.");
    }

    @Transactional
    public void transition(Complaint complaint, ComplaintStatus expected, ComplaintStatus target, AppUser by, String note) {
        if (complaint.getStatus() != expected)
            throw new InvalidWorkflowException("Complaint status changed. Refresh the page and try again.");
        complaint.setStatus(target);
        complaint.addHistory(new ComplaintStatusHistory(expected, target, by, note));
    }

    @Transactional(readOnly = true)
    public boolean hasPhoto(String storedName) { return complaints.findByPhotoFileName(storedName).isPresent(); }
    @Transactional(readOnly = true)
    public boolean canViewPhoto(String storedName, AppUser requester, WorkOrderService orders) {
        Complaint complaint = complaints.findByPhotoFileName(storedName).orElseThrow(() -> new NotFoundException("Image not found."));
        if (requester.getRole() == UserRole.ADMIN || complaint.getReporter().getId().equals(requester.getId())) return true;
        return orders.isAssignedWorker(complaint.getId(), requester);
    }
    @Transactional(readOnly = true)
    public long count(ComplaintStatus status) { return complaints.countByStatus(status); }
    @Transactional(readOnly = true)
    public long criticalOpenCount() { return complaints.countCriticalOpen(); }
    @Transactional(readOnly = true)
    public java.util.List<Complaint> recent() { return complaints.findTop8ByOrderByCreatedAtDesc(); }
    @Transactional(readOnly = true)
    public java.util.List<Complaint> criticalOpen() { return complaints.findCriticalOpen(PageRequest.of(0, 8)); }
    @Transactional(readOnly = true)
    public long totalCount() { return complaints.count(); }
    @Transactional(readOnly = true)
    public java.util.List<Object[]> byCategory() { return complaints.countByCategory(); }
    @Transactional(readOnly = true)
    public java.util.List<Object[]> byStatus() { return complaints.countByStatus(); }
    @Transactional(readOnly = true)
    public java.util.List<Object[]> monthly(LocalDateTime since) { return complaints.countByMonthSince(since); }

    private String generateCode() {
        String code;
        do { code = "CMP-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT); }
        while (complaints.findByComplaintCodeIgnoreCase(code).isPresent());
        return code;
    }
}
