package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.MaintenanceRecordRepository;
import com.civictrack.repository.UserRepository;
import com.civictrack.repository.WorkOrderRepository;
import com.civictrack.web.form.CompletionForm;
import com.civictrack.web.form.AssignmentForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkOrderServiceTest {
    @Mock WorkOrderRepository orders;
    @Mock UserRepository users;
    @Mock AssetRepository assets;
    @Mock MaintenanceRecordRepository records;
    @Mock ComplaintService complaints;

    private WorkOrderService service() { return new WorkOrderService(orders, users, assets, records, complaints); }

    @Test
    void administratorCanAssignVerifiedComplaintToActiveWorkerAndAsset() {
        AppUser admin = mock(AppUser.class);
        AppUser worker = mock(AppUser.class);
        when(worker.getRole()).thenReturn(UserRole.WORKER);
        when(worker.isEnabled()).thenReturn(true);
        when(worker.getFullName()).thenReturn("Sample Worker");
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.VERIFIED);
        complaint.setSeverity(ComplaintSeverity.HIGH);
        complaint.setDescription("Sample infrastructure issue");
        Asset asset = new Asset();
        asset.setName("Sample Road");
        when(complaints.requireById(14L)).thenReturn(complaint);
        when(users.findById(8L)).thenReturn(Optional.of(worker));
        when(assets.findById(6L)).thenReturn(Optional.of(asset));
        when(orders.findByComplaintId(14L)).thenReturn(Optional.empty());
        when(orders.save(any(WorkOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WorkOrder order = service().assign(14L,
                new AssignmentForm(8L, 6L, ComplaintSeverity.HIGH, "Inspect the affected area.", LocalDate.now().plusDays(3)), admin);

        assertEquals(WorkOrderStatus.ASSIGNED, order.getStatus());
        assertEquals(worker, order.getWorker());
        assertEquals(asset, order.getAsset());
        assertEquals(AssetCondition.UNDER_MAINTENANCE, asset.getCondition());
        verify(complaints).transition(complaint, ComplaintStatus.VERIFIED, ComplaintStatus.ASSIGNED, admin,
                "Maintenance work assigned to a worker.");
    }

    @Test
    void workerCanAcceptOnlyTheirAssignedOrder() {
        AppUser worker = mock(AppUser.class);
        when(worker.getId()).thenReturn(11L);
        WorkOrder order = new WorkOrder();
        order.setWorker(worker);
        order.setStatus(WorkOrderStatus.ASSIGNED);
        when(orders.findById(4L)).thenReturn(Optional.of(order));

        service().accept(4L, worker);

        assertEquals(WorkOrderStatus.ACCEPTED, order.getStatus());
        assertNotNull(order.getAcceptedAt());
        assertEquals("Work accepted.", order.getUpdates().getFirst().getNote());
    }

    @Test
    void workerCannotOpenSomeoneElsesOrder() {
        AppUser owner = mock(AppUser.class);
        AppUser other = mock(AppUser.class);
        when(owner.getId()).thenReturn(1L);
        when(other.getId()).thenReturn(2L);
        WorkOrder order = new WorkOrder();
        order.setWorker(owner);
        when(orders.findById(4L)).thenReturn(Optional.of(order));

        assertThrows(NotFoundException.class, () -> service().requireForWorker(4L, other));
    }

    @Test
    void cannotStartWorkBeforeAcceptingIt() {
        AppUser worker = mock(AppUser.class);
        when(worker.getId()).thenReturn(3L);
        WorkOrder order = new WorkOrder();
        order.setWorker(worker);
        order.setStatus(WorkOrderStatus.ASSIGNED);
        when(orders.findById(2L)).thenReturn(Optional.of(order));

        assertThrows(InvalidWorkflowException.class, () -> service().start(2L, worker));
        assertEquals(WorkOrderStatus.ASSIGNED, order.getStatus());
    }

    @Test
    void completedWorkCreatesMaintenanceRecordAndRequiresReview() {
        AppUser worker = mock(AppUser.class);
        when(worker.getId()).thenReturn(3L);
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.IN_PROGRESS);
        complaint.setDescription("Sample issue description for tests");
        Asset asset = new Asset();
        WorkOrder order = new WorkOrder();
        order.setWorker(worker);
        order.setComplaint(complaint);
        order.setAsset(asset);
        order.setStatus(WorkOrderStatus.IN_PROGRESS);
        when(orders.findById(9L)).thenReturn(Optional.of(order));

        service().complete(9L, new CompletionForm("Repaired and checked the sample asset.", new BigDecimal("120.50"), LocalDate.now()), worker);

        assertEquals(WorkOrderStatus.COMPLETED, order.getStatus());
        assertNotNull(order.getMaintenanceRecord());
        assertEquals(new BigDecimal("120.50"), order.getMaintenanceRecord().getCost());
        assertFalse(order.getMaintenanceRecord().isVerified());
        assertEquals(AssetCondition.NEEDS_INSPECTION, asset.getCondition());
        verify(complaints).transition(complaint, ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED, worker,
                "Worker marked the repair complete; administrator verification is pending.");
    }

    @Test
    void administratorVerifiesCompletedRepairAndClosesComplaint() {
        AppUser admin = mock(AppUser.class);
        AppUser worker = mock(AppUser.class);
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.RESOLVED);
        Asset asset = new Asset();
        MaintenanceRecord record = new MaintenanceRecord();
        LocalDate maintenanceDate = LocalDate.now().minusDays(1);
        record.setMaintenanceDate(maintenanceDate);
        WorkOrder order = new WorkOrder();
        order.setComplaint(complaint);
        order.setAsset(asset);
        order.setWorker(worker);
        order.setStatus(WorkOrderStatus.COMPLETED);
        order.setMaintenanceRecord(record);
        when(orders.findByComplaintId(22L)).thenReturn(Optional.of(order));

        service().closeComplaint(22L, admin);

        assertTrue(record.isVerified());
        assertEquals(AssetCondition.OPERATIONAL, asset.getCondition());
        assertEquals(maintenanceDate, asset.getLastMaintenanceDate());
        verify(complaints).closeResolved(complaint, admin);
    }
}
