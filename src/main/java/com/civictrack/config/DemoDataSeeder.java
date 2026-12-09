package com.civictrack.config;

import com.civictrack.domain.*;
import com.civictrack.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DemoDataSeeder implements ApplicationRunner {
    private final UserRepository users;
    private final AssetRepository assets;
    private final ComplaintRepository complaints;
    private final WorkOrderRepository orders;
    private final MaintenanceRecordRepository maintenance;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String demoPassword;

    public DemoDataSeeder(UserRepository users, AssetRepository assets, ComplaintRepository complaints,
                          WorkOrderRepository orders, MaintenanceRecordRepository maintenance,
                          PasswordEncoder passwordEncoder,
                          @Value("${civictrack.demo-data.enabled:true}") boolean enabled,
                          @Value("${civictrack.demo-password:CivicTrackDemo!2026}") String demoPassword) {
        this.users = users;
        this.assets = assets;
        this.complaints = complaints;
        this.orders = orders;
        this.maintenance = maintenance;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || users.count() > 0) return;
        AppUser admin = users.save(user("admin@civictrack.local", "CivicTrack Administrator", UserRole.ADMIN));
        List<AppUser> citizens = new ArrayList<>();
        for (int i = 1; i <= 5; i++) citizens.add(users.save(user("citizen" + i + "@civictrack.local", "Demo Citizen " + i, UserRole.CITIZEN)));
        List<AppUser> workers = new ArrayList<>();
        String[] workerNames = {"Asha Menon", "Arjun Rao", "Meera Nair", "Dev Patel", "Kavya Iyer"};
        for (int i = 0; i < workerNames.length; i++) workers.add(users.save(user("worker" + (i + 1) + "@civictrack.local", workerNames[i], UserRole.WORKER)));

        AssetCategory[] categories = AssetCategory.values();
        AssetCondition[] conditions = {AssetCondition.OPERATIONAL, AssetCondition.OPERATIONAL, AssetCondition.NEEDS_INSPECTION,
                AssetCondition.UNDER_MAINTENANCE, AssetCondition.DAMAGED, AssetCondition.OPERATIONAL, AssetCondition.OPERATIONAL,
                AssetCondition.NEEDS_INSPECTION, AssetCondition.OPERATIONAL, AssetCondition.DAMAGED};
        String[] assetNames = {"North Loop Road", "Maple Street Light", "Cedar Water Tank", "East Ward Drain", "Riverside Park",
                "Central Bus Shelter", "Market Lane Toilet", "Oak Avenue Bin", "Community Road Bridge", "Library Crossing Signal",
                "West Field Lights", "Hillview Drain Channel", "South Square Park Bench", "Transit Bay Shelter", "Lakeside Water Point",
                "School Road Surface", "Garden Street Light", "Old Mill Drain Cover", "Civic Plaza Bin", "Ward 4 Public Toilet"};
        List<Asset> allAssets = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Asset asset = new Asset();
            asset.setAssetCode(String.format("DEMO-AST-%03d", i + 1));
            asset.setName(assetNames[i]);
            asset.setCategory(categories[i % (categories.length - 1)]);
            asset.setDescription("Fictional infrastructure record included for the CivicTrack college demonstration.");
            asset.setLocation("Demo Sector " + (i % 5 + 1) + ", Sample Ward " + (i % 3 + 1));
            // These points form a fictional sample grid and do not identify real municipal assets.
            asset.setLatitude(12.9400 + (i % 5) * 0.006 + (i / 5) * 0.001);
            asset.setLongitude(77.5800 + (i / 5) * 0.007 + (i % 5) * 0.001);
            asset.setInstallationDate(LocalDate.now().minusDays(300 + i * 23L));
            asset.setCondition(conditions[i % conditions.length]);
            asset.setCreatedBy(admin);
            asset.setDemoRecord(true);
            allAssets.add(asset);
        }
        assets.saveAll(allAssets);

        ComplaintStatus[] statuses = {
                ComplaintStatus.REPORTED, ComplaintStatus.REPORTED, ComplaintStatus.REPORTED, ComplaintStatus.REPORTED,
                ComplaintStatus.UNDER_VERIFICATION, ComplaintStatus.UNDER_VERIFICATION,
                ComplaintStatus.VERIFIED, ComplaintStatus.VERIFIED, ComplaintStatus.VERIFIED,
                ComplaintStatus.ASSIGNED, ComplaintStatus.ASSIGNED, ComplaintStatus.IN_PROGRESS,
                ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, ComplaintStatus.REJECTED
        };
        ComplaintSeverity[] severities = {ComplaintSeverity.HIGH, ComplaintSeverity.MEDIUM, ComplaintSeverity.CRITICAL,
                ComplaintSeverity.LOW, ComplaintSeverity.HIGH, ComplaintSeverity.MEDIUM, ComplaintSeverity.CRITICAL,
                ComplaintSeverity.HIGH, ComplaintSeverity.MEDIUM, ComplaintSeverity.HIGH, ComplaintSeverity.MEDIUM,
                ComplaintSeverity.CRITICAL, ComplaintSeverity.HIGH, ComplaintSeverity.MEDIUM, ComplaintSeverity.LOW};
        String[] issues = {
                "A pothole is forming near the curb and is difficult to see after rain.",
                "The streetlight does not turn on after sunset.",
                "A drain cover is loose and may be unsafe for pedestrians.",
                "The public bin is damaged and needs inspection.",
                "Water is collecting beside the road after light rain.",
                "The park pathway has a cracked section near the entrance.",
                "The bus shelter roof panel appears loose.",
                "The streetlight flickers and turns off intermittently.",
                "The road surface has a widening crack near the crossing.",
                "The drain is partially blocked and water flow is slow.",
                "The water point tap is leaking continuously.",
                "A damaged handrail needs repair before regular use.",
                "The park gate hinge has been repaired and needs review.",
                "The crossing light was repaired and is ready for inspection.",
                "This report is a duplicate of an existing record in the sample dataset."
        };
        List<Complaint> seededComplaints = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < 15; i++) {
            Complaint complaint = new Complaint();
            complaint.setComplaintCode(String.format("DEMO-CMP-%03d", i + 1));
            complaint.setReporter(citizens.get(i % citizens.size()));
            Asset asset = allAssets.get((i * 3) % allAssets.size());
            complaint.setAsset(asset);
            complaint.setCategory(asset.getCategory());
            complaint.setDescription(issues[i]);
            complaint.setSeverity(severities[i]);
            complaint.setStatus(statuses[i]);
            complaint.setLocation(asset.getLocation());
            complaint.setLatitude(asset.getLatitude());
            complaint.setLongitude(asset.getLongitude());
            complaint.setDemoRecord(true);
            complaint.setCreatedAt(now.minusDays((15 - i) * 18L));
            complaint.addHistory(new ComplaintStatusHistory(null, ComplaintStatus.REPORTED, complaint.getReporter(), "Fictional demonstration report submitted."));
            if (statuses[i] == ComplaintStatus.UNDER_VERIFICATION) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.UNDER_VERIFICATION, admin, "Review started."));
            } else if (statuses[i] == ComplaintStatus.VERIFIED) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.VERIFIED, admin, "Verified for demonstration."));
            } else if (statuses[i] == ComplaintStatus.ASSIGNED) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.VERIFIED, admin, "Verified for demonstration."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.VERIFIED, ComplaintStatus.ASSIGNED, admin, "Assigned to a demo worker."));
            } else if (statuses[i] == ComplaintStatus.IN_PROGRESS) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.VERIFIED, admin, "Verified for demonstration."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.VERIFIED, ComplaintStatus.ASSIGNED, admin, "Assigned to a demo worker."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.ASSIGNED, ComplaintStatus.IN_PROGRESS, workers.get(0), "Worker started sample maintenance."));
            } else if (statuses[i] == ComplaintStatus.RESOLVED || statuses[i] == ComplaintStatus.CLOSED) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.VERIFIED, admin, "Verified for demonstration."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.VERIFIED, ComplaintStatus.ASSIGNED, admin, "Assigned to a demo worker."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.ASSIGNED, ComplaintStatus.IN_PROGRESS, workers.get(1), "Worker started sample maintenance."));
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, workers.get(1), "Sample repair completed."));
                if (statuses[i] == ComplaintStatus.CLOSED)
                    complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED, admin, "Sample repair verified."));
            } else if (statuses[i] == ComplaintStatus.REJECTED) {
                complaint.addHistory(new ComplaintStatusHistory(ComplaintStatus.REPORTED, ComplaintStatus.REJECTED, admin, "Rejected as a duplicate in the fictional sample data."));
            }
            seededComplaints.add(complaint);
        }
        complaints.saveAll(seededComplaints);

        for (int i = 9; i <= 13; i++) {
            Complaint complaint = seededComplaints.get(i);
            WorkOrder order = new WorkOrder();
            order.setWorkOrderCode(String.format("DEMO-WO-%03d", i - 8));
            order.setComplaint(complaint);
            order.setAsset(complaint.getAsset());
            order.setWorker(workers.get((i - 9) % workers.size()));
            order.setAssignedBy(admin);
            order.setPriority(complaint.getSeverity());
            order.setInstructions("Fictional sample assignment. Record findings and follow the standard safety procedure.");
            order.setDueDate(LocalDate.now().plusDays(i < 11 ? 5 : -2));
            order.setCreatedAt(now.minusDays(10 - (i - 9)));
            WorkOrderStatus orderStatus = switch (i) {
                case 9, 10 -> WorkOrderStatus.ASSIGNED;
                case 11 -> WorkOrderStatus.IN_PROGRESS;
                default -> WorkOrderStatus.COMPLETED;
            };
            order.setStatus(orderStatus);
            order.addUpdate(new WorkOrderUpdate(null, WorkOrderStatus.ASSIGNED, admin, "Assigned for fictional demonstration."));
            if (orderStatus == WorkOrderStatus.IN_PROGRESS) {
                order.setAcceptedAt(now.minusDays(3));
                order.setStartedAt(now.minusDays(2));
                order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, order.getWorker(), "Accepted sample assignment."));
                order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS, order.getWorker(), "Inspection and repair underway."));
            } else if (orderStatus == WorkOrderStatus.COMPLETED) {
                order.setAcceptedAt(now.minusDays(7));
                order.setStartedAt(now.minusDays(6));
                order.setCompletedAt(now.minusDays(3));
                order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, order.getWorker(), "Accepted sample assignment."));
                order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS, order.getWorker(), "Repair work underway."));
                order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.COMPLETED, order.getWorker(), "Sample repair submitted."));
                orders.save(order);
                MaintenanceRecord record = new MaintenanceRecord();
                record.setWorkOrder(order);
                record.setAsset(order.getAsset());
                record.setComplaint(complaint);
                record.setWorker(order.getWorker());
                record.setIssueDescription(complaint.getDescription());
                record.setRepairPerformed(i == 13 ? "Replaced the damaged component and checked operation." : "Cleared the obstruction and inspected the affected area.");
                record.setMaintenanceDate(LocalDate.now().minusDays(i == 13 ? 4 : 2));
                record.setCost(new BigDecimal(i == 13 ? "1850.00" : "960.50"));
                record.setVerified(i == 13);
                order.setMaintenanceRecord(record);
                maintenance.save(record);
                order.getAsset().setCondition(i == 13 ? AssetCondition.OPERATIONAL : AssetCondition.NEEDS_INSPECTION);
                if (i == 13) order.getAsset().setLastMaintenanceDate(record.getMaintenanceDate());
            }
            orders.save(order);
            if (orderStatus == WorkOrderStatus.ASSIGNED || orderStatus == WorkOrderStatus.IN_PROGRESS)
                order.getAsset().setCondition(AssetCondition.UNDER_MAINTENANCE);
        }
    }

    private AppUser user(String email, String name, UserRole role) {
        return new AppUser(email, passwordEncoder.encode(demoPassword), name, null, role);
    }
}
