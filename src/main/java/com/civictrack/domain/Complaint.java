package com.civictrack.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "complaints", indexes = {
        @Index(name = "idx_complaints_status_created", columnList = "status, created_at"),
        @Index(name = "idx_complaints_severity", columnList = "severity")
})
public class Complaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "complaint_code", nullable = false, unique = true, length = 28)
    private String complaintCode;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private AppUser reporter;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32)
    private AssetCategory category;
    @Column(nullable = false, length = 1800)
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private ComplaintSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private ComplaintStatus status;
    @Column(nullable = false, length = 240)
    private String location;
    private Double latitude;
    private Double longitude;
    @Column(name = "photo_file_name", length = 100)
    private String photoFileName;
    @Column(name = "demo_record", nullable = false)
    private boolean demoRecord;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("changedAt ASC, id ASC")
    private List<ComplaintStatusHistory> history = new ArrayList<>();
    @Version
    private long version;

    public Complaint() { }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }
    public void addHistory(ComplaintStatusHistory item) { history.add(item); item.setComplaint(this); }

    public Long getId() { return id; }
    public String getComplaintCode() { return complaintCode; }
    public void setComplaintCode(String complaintCode) { this.complaintCode = complaintCode; }
    public AppUser getReporter() { return reporter; }
    public void setReporter(AppUser reporter) { this.reporter = reporter; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }
    public AssetCategory getCategory() { return category; }
    public void setCategory(AssetCategory category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ComplaintSeverity getSeverity() { return severity; }
    public void setSeverity(ComplaintSeverity severity) { this.severity = severity; }
    public ComplaintStatus getStatus() { return status; }
    public void setStatus(ComplaintStatus status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getPhotoFileName() { return photoFileName; }
    public void setPhotoFileName(String photoFileName) { this.photoFileName = photoFileName; }
    public boolean isDemoRecord() { return demoRecord; }
    public void setDemoRecord(boolean demoRecord) { this.demoRecord = demoRecord; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<ComplaintStatusHistory> getHistory() { return history; }
}
