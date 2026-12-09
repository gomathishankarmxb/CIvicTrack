package com.civictrack.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "work_order_updates", indexes = @Index(name = "idx_work_updates_order_time", columnList = "work_order_id, created_at"))
public class WorkOrderUpdate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_order_id", nullable = false)
    private WorkOrder workOrder;
    @Enumerated(EnumType.STRING) @Column(name = "previous_status", length = 20)
    private WorkOrderStatus previousStatus;
    @Enumerated(EnumType.STRING) @Column(name = "new_status", nullable = false, length = 20)
    private WorkOrderStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by_id", nullable = false)
    private AppUser changedBy;
    @Column(length = 1000)
    private String note;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WorkOrderUpdate() { }
    public WorkOrderUpdate(WorkOrderStatus previousStatus, WorkOrderStatus newStatus, AppUser changedBy, String note) {
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.note = note;
    }
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public WorkOrder getWorkOrder() { return workOrder; }
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; }
    public WorkOrderStatus getPreviousStatus() { return previousStatus; }
    public WorkOrderStatus getNewStatus() { return newStatus; }
    public AppUser getChangedBy() { return changedBy; }
    public String getNote() { return note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
