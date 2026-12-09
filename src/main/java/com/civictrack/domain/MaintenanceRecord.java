package com.civictrack.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_records", indexes = @Index(name = "idx_maintenance_asset_date", columnList = "asset_id, maintenance_date"))
public class MaintenanceRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_order_id", nullable = false, unique = true)
    private WorkOrder workOrder;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private AppUser worker;
    @Column(name = "issue_description", nullable = false, length = 1800)
    private String issueDescription;
    @Column(name = "repair_performed", nullable = false, length = 1800)
    private String repairPerformed;
    @Column(name = "maintenance_date", nullable = false)
    private LocalDate maintenanceDate;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cost;
    @Column(nullable = false)
    private boolean verified;

    public MaintenanceRecord() { }
    public Long getId() { return id; }
    public WorkOrder getWorkOrder() { return workOrder; }
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }
    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }
    public AppUser getWorker() { return worker; }
    public void setWorker(AppUser worker) { this.worker = worker; }
    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
    public String getRepairPerformed() { return repairPerformed; }
    public void setRepairPerformed(String repairPerformed) { this.repairPerformed = repairPerformed; }
    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDate maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
}
