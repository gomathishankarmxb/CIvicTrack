package com.civictrack.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "complaint_status_history", indexes = @Index(name = "idx_status_history_complaint_time", columnList = "complaint_id, changed_at"))
public class ComplaintStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;
    @Enumerated(EnumType.STRING) @Column(name = "previous_status", length = 24)
    private ComplaintStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(name = "new_status", nullable = false, length = 24)
    private ComplaintStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by_id", nullable = false)
    private AppUser changedBy;
    @Column(length = 500)
    private String note;
    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    public ComplaintStatusHistory() { }
    public ComplaintStatusHistory(ComplaintStatus previousStatus, ComplaintStatus newStatus, AppUser changedBy, String note) {
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.note = note;
    }
    @PrePersist void onCreate() { changedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }
    public ComplaintStatus getPreviousStatus() { return previousStatus; }
    public ComplaintStatus getNewStatus() { return newStatus; }
    public AppUser getChangedBy() { return changedBy; }
    public String getNote() { return note; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
