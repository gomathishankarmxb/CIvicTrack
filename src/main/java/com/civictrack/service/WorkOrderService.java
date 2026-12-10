package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.MaintenanceRecordRepository;
import com.civictrack.repository.UserRepository;
import com.civictrack.repository.WorkOrderRepository;
import com.civictrack.web.form.AssignmentForm;
import com.civictrack.web.form.CompletionForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class WorkOrderService {
    private final WorkOrderRepository orders;
    private final UserRepository users;
    private final AssetRepository assets;
    private final MaintenanceRecordRepository records;
    private final ComplaintService complaints;

    public WorkOrderService(WorkOrderRepository orders, UserRepository users, AssetRepository assets,
                            MaintenanceRecordRepository records, ComplaintService complaints) {
        this.orders = orders;
        this.users = users;
        this.assets = assets;
        this.records = records;
        this.complaints = complaints;
    }

    @Transactional
    public WorkOrder assign(long complaintId, AssignmentForm form, AppUser admin) {
        Complaint complaint = complaints.requireById(complaintId);
        if (complaint.getStatus() != ComplaintStatus.VERIFIED && complaint.getStatus() != ComplaintStatus.ASSIGNED
                && complaint.getStatus() != ComplaintStatus.IN_PROGRESS)
            throw new InvalidWorkflowException("Verify the complaint before assigning maintenance.");
        AppUser worker = users.findById(form.workerId()).filter(u -> u.getRole() == UserRole.WORKER && u.isEnabled())
                .orElseThrow(() -> new InvalidWorkflowException("Choose an active maintenance worker."));
        Asset asset;
        if (form.assetId() != null) {
            asset = assets.findById(form.assetId()).filter(a -> !a.isArchived())
                    .orElseThrow(() -> new InvalidWorkflowException("Choose an active asset."));
            complaint.setAsset(asset);
        } else if (complaint.getAsset() != null && !complaint.getAsset().isArchived()) {
            asset = complaint.getAsset();
        } else {
            throw new InvalidWorkflowException("Select the asset that needs maintenance.");
        }
        if (asset.getCondition() == AssetCondition.DECOMMISSIONED)
            throw new InvalidWorkflowException("Decommissioned assets cannot receive new maintenance assignments.");

        WorkOrder order = orders.findByComplaintId(complaintId).orElse(null);
        if (order == null) {
            order = new WorkOrder();
            order.setWorkOrderCode("WO-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT));
            order.setComplaint(complaint);
            order.setAsset(asset);
            order.setAssignedBy(admin);
            order.setStatus(WorkOrderStatus.ASSIGNED);
            order.setWorker(worker);
            order.setPriority(form.priority());
            order.setInstructions(form.instructions());
            order.setDueDate(form.dueDate());
            order.addUpdate(new WorkOrderUpdate(null, WorkOrderStatus.ASSIGNED, admin,
                    "Assigned to " + worker.getFullName() + (form.instructions() == null || form.instructions().isBlank() ? "." : ". " + form.instructions().trim())));
            orders.save(order);
        } else {
            if (order.getStatus() == WorkOrderStatus.COMPLETED)
                throw new InvalidWorkflowException("Completed work orders cannot be reassigned.");
            WorkOrderStatus previous = order.getStatus();
            AppUser previousWorker = order.getWorker();
            order.setWorker(worker);
            order.setAssignedBy(admin);
            order.setPriority(form.priority());
            order.setInstructions(form.instructions());
            order.setDueDate(form.dueDate());
            order.setStatus(WorkOrderStatus.ASSIGNED);
            order.setAcceptedAt(null);
            order.setStartedAt(null);
            order.addUpdate(new WorkOrderUpdate(previous, WorkOrderStatus.ASSIGNED, admin,
                    "Reassigned from " + previousWorker.getFullName() + " to " + worker.getFullName() + "."));
        }
        asset.setCondition(AssetCondition.UNDER_MAINTENANCE);
        if (complaint.getStatus() != ComplaintStatus.ASSIGNED)
            complaints.transition(complaint, complaint.getStatus(), ComplaintStatus.ASSIGNED, admin, "Maintenance work assigned to a worker.");
        return order;
    }

    @Transactional(readOnly = true)
    public List<WorkOrder> forWorker(AppUser worker) { return orders.findByWorkerOrderByDueDateAscCreatedAtDesc(worker); }
    @Transactional(readOnly = true)
    public WorkOrder requireForWorker(long id, AppUser worker) {
        WorkOrder order = orders.findById(id).orElseThrow(() -> new NotFoundException("Work order not found."));
        if (!order.getWorker().getId().equals(worker.getId())) throw new NotFoundException("Work order not found.");
        return order;
    }
    @Transactional(readOnly = true)
    public WorkOrder requireById(long id) { return orders.findById(id).orElseThrow(() -> new NotFoundException("Work order not found.")); }
    @Transactional(readOnly = true)
    public java.util.Optional<WorkOrder> findForComplaint(long complaintId) { return orders.findByComplaintId(complaintId); }
    @Transactional(readOnly = true)
    public List<WorkOrder> all() { return orders.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public List<WorkOrder> awaitingVerification() {
        return orders.findByStatusAndMaintenanceRecord_VerifiedFalseOrderByCompletedAtDesc(WorkOrderStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public List<WorkOrder> recentAwaitingVerification() {
        return orders.findTop5ByStatusAndMaintenanceRecord_VerifiedFalseOrderByCompletedAtDesc(WorkOrderStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public long awaitingVerificationCount() {
        return orders.countByStatusAndMaintenanceRecord_VerifiedFalse(WorkOrderStatus.COMPLETED);
    }

    @Transactional
    public void accept(long id, AppUser worker) {
        WorkOrder order = requireForWorker(id, worker);
        move(order, WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, worker, "Work accepted.");
        order.setAcceptedAt(LocalDateTime.now());
    }

    @Transactional
    public void start(long id, AppUser worker) {
        WorkOrder order = requireForWorker(id, worker);
        move(order, WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS, worker, "Maintenance started.");
        order.setStartedAt(LocalDateTime.now());
        Complaint complaint = order.getComplaint();
        complaints.transition(complaint, ComplaintStatus.ASSIGNED, ComplaintStatus.IN_PROGRESS, worker, "Worker started maintenance.");
    }

    @Transactional
    public void addProgress(long id, String note, AppUser worker) {
        WorkOrder order = requireForWorker(id, worker);
        if (order.getStatus() != WorkOrderStatus.IN_PROGRESS) throw new InvalidWorkflowException("Start the work before adding progress.");
        order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.IN_PROGRESS, worker, note.trim()));
    }

    @Transactional
    public void complete(long id, CompletionForm form, AppUser worker) {
        WorkOrder order = requireForWorker(id, worker);
        if (order.getStatus() != WorkOrderStatus.IN_PROGRESS) throw new InvalidWorkflowException("Only work in progress can be completed.");
        if (form.maintenanceDate().isAfter(java.time.LocalDate.now())) throw new InvalidWorkflowException("Maintenance date cannot be in the future.");
        order.setStatus(WorkOrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.COMPLETED, worker,
                "Repair submitted for administrator verification."));
        MaintenanceRecord record = new MaintenanceRecord();
        record.setWorkOrder(order);
        record.setAsset(order.getAsset());
        record.setComplaint(order.getComplaint());
        record.setWorker(worker);
        record.setIssueDescription(order.getComplaint().getDescription());
        record.setRepairPerformed(form.repairPerformed().trim());
        record.setMaintenanceDate(form.maintenanceDate());
        record.setCost(form.cost());
        record.setVerified(false);
        order.setMaintenanceRecord(record);
        records.save(record);
        long otherActiveOrders = orders.countByAssetAndStatusIn(order.getAsset(), List.of(
                WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS));
        order.getAsset().setCondition(otherActiveOrders > 0 ? AssetCondition.UNDER_MAINTENANCE : AssetCondition.NEEDS_INSPECTION);
        complaints.transition(order.getComplaint(), ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, worker,
                "Worker marked the repair complete; administrator verification is pending.");
    }

    @Transactional
    public void closeComplaint(long complaintId, AppUser admin) {
        WorkOrder order = orders.findByComplaintId(complaintId).orElseThrow(() -> new NotFoundException("Maintenance assignment not found."));
        if (order.getStatus() != WorkOrderStatus.COMPLETED || order.getMaintenanceRecord() == null)
            throw new InvalidWorkflowException("The worker must submit completed work before it can be verified.");
        if (order.getComplaint().getStatus() != ComplaintStatus.RESOLVED)
            throw new InvalidWorkflowException("Only resolved complaints can be closed.");
        MaintenanceRecord record = order.getMaintenanceRecord();
        if (record.isVerified()) throw new InvalidWorkflowException("This repair has already been verified.");
        record.setVerified(true);
        order.addUpdate(new WorkOrderUpdate(WorkOrderStatus.COMPLETED, WorkOrderStatus.COMPLETED, admin,
                "Administrator verified the repair and closed the complaint."));
        long otherActiveOrders = orders.countByAssetAndStatusIn(order.getAsset(), List.of(
                WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS));
        boolean otherPendingVerification = records.findByAssetOrderByMaintenanceDateDesc(order.getAsset()).stream()
                .anyMatch(item -> item != record && !item.isVerified());
        if (otherActiveOrders > 0) order.getAsset().setCondition(AssetCondition.UNDER_MAINTENANCE);
        else if (otherPendingVerification) order.getAsset().setCondition(AssetCondition.NEEDS_INSPECTION);
        else order.getAsset().setCondition(AssetCondition.OPERATIONAL);
        if (order.getAsset().getLastMaintenanceDate() == null
                || record.getMaintenanceDate().isAfter(order.getAsset().getLastMaintenanceDate()))
            order.getAsset().setLastMaintenanceDate(record.getMaintenanceDate());
        complaints.closeResolved(order.getComplaint(), admin);
    }

    @Transactional(readOnly = true)
    public boolean isAssignedWorker(long complaintId, AppUser worker) {
        return orders.findByComplaintId(complaintId).map(order -> order.getWorker().getId().equals(worker.getId())).orElse(false);
    }
    @Transactional(readOnly = true)
    public long count(WorkOrderStatus status) { return orders.countByStatus(status); }
    @Transactional(readOnly = true)
    public long inProgressCount() { return orders.countByStatusIn(List.of(WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS)); }
    @Transactional(readOnly = true)
    public long workerCount(AppUser worker, WorkOrderStatus status) { return orders.countByWorkerAndStatus(worker, status); }
    @Transactional(readOnly = true)
    public long overdueCount() { return orders.countOverdue(); }
    @Transactional(readOnly = true)
    public List<WorkOrder> workerDashboard(AppUser worker) { return orders.findByWorkerAndStatusInOrderByDueDateAsc(worker, List.of(WorkOrderStatus.ASSIGNED, WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS)); }

    private void move(WorkOrder order, WorkOrderStatus expected, WorkOrderStatus target, AppUser by, String note) {
        if (order.getStatus() != expected) throw new InvalidWorkflowException("This work order cannot move from " + order.getStatus() + " to " + target + ".");
        order.setStatus(target);
        order.addUpdate(new WorkOrderUpdate(expected, target, by, note));
    }
}
