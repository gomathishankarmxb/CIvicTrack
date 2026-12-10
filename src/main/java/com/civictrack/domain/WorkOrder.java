package com.civictrack.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_orders", indexes = {
        @Index(name = "idx_work_orders_worker_status", columnList = "worker_id, status"),
        @Index(name = "idx_work_orders_due_date", columnList = "due_date")
})
public class WorkOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "work_order_code", nullable = false, unique = true, length = 28)
    private String workOrderCode;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private AppUser worker;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_by_id", nullable = false)
    private AppUser assignedBy;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private ComplaintSeverity priority;
    @Column(length = 1000)
    private String instructions;
    @Column(name = "due_date")
    private LocalDate dueDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private WorkOrderStatus status;
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "workOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC, id ASC")
    private List<WorkOrderUpdate> updates = new ArrayList<>();
    @OneToOne(mappedBy = "workOrder", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private MaintenanceRecord maintenanceRecord;
    @Version
    private long version;

    public WorkOrder() { }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public void addUpdate(WorkOrderUpdate update) { updates.add(update); update.setWorkOrder(this); }
    public Long getId() { return id; }
    public String getWorkOrderCode() { return workOrderCode; }
    public void setWorkOrderCode(String workOrderCode) { this.workOrderCode = workOrderCode; }
    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }
    public AppUser getWorker() { return worker; }
    public void setWorker(AppUser worker) { this.worker = worker; }
    public AppUser getAssignedBy() { return assignedBy; }
    public void setAssignedBy(AppUser assignedBy) { this.assignedBy = assignedBy; }
    public ComplaintSeverity getPriority() { return priority; }
    public void setPriority(ComplaintSeverity priority) { this.priority = priority; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public WorkOrderStatus getStatus() { return status; }
    public void setStatus(WorkOrderStatus status) { this.status = status; }
    public boolean isAwaitingVerification() {
        return status == WorkOrderStatus.COMPLETED && maintenanceRecord != null && !maintenanceRecord.isVerified();
    }
    public String getDisplayStatus() {
        return isAwaitingVerification() ? "Awaiting verification" : status.name().replace('_', ' ');
    }
    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime acceptedAt) { this.acceptedAt = acceptedAt; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<WorkOrderUpdate> getUpdates() { return updates; }
    public MaintenanceRecord getMaintenanceRecord() { return maintenanceRecord; }
    public void setMaintenanceRecord(MaintenanceRecord maintenanceRecord) { this.maintenanceRecord = maintenanceRecord; }
}
