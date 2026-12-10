package com.civictrack.web;

import com.civictrack.domain.Complaint;
import com.civictrack.domain.MaintenanceRecord;
import com.civictrack.domain.WorkOrder;
import com.civictrack.service.AssetService;
import com.civictrack.service.ComplaintService;
import com.civictrack.service.CurrentUserService;
import com.civictrack.service.UserAccountService;
import com.civictrack.service.WorkOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminComplaintReviewControllerTest {
    @Test
    void administratorCanRetrieveRepairSubmissionAndVerificationState() {
        ComplaintService complaints = mock(ComplaintService.class);
        WorkOrderService orders = mock(WorkOrderService.class);
        ComplaintController controller = new ComplaintController(complaints, mock(AssetService.class),
                mock(UserAccountService.class), orders, mock(CurrentUserService.class));
        Complaint complaint = mock(Complaint.class);
        when(complaint.getId()).thenReturn(12L);
        when(complaint.getStatus()).thenReturn(com.civictrack.domain.ComplaintStatus.RESOLVED);
        WorkOrder order = new WorkOrder();
        order.setStatus(com.civictrack.domain.WorkOrderStatus.COMPLETED);
        MaintenanceRecord repair = new MaintenanceRecord();
        repair.setRepairPerformed("Replaced the failed component and tested the repaired asset.");
        repair.setMaintenanceDate(LocalDate.of(2026, 12, 10));
        repair.setCost(new BigDecimal("1275.50"));
        repair.setVerified(false);
        order.setMaintenanceRecord(repair);
        when(complaints.requireById(12L)).thenReturn(complaint);
        when(orders.findForComplaint(12L)).thenReturn(Optional.of(order));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.adminDetails(12L, model);

        assertEquals("complaints/admin-detail", view);
        assertEquals(order, model.getAttribute("workOrder"));
        WorkOrder reviewed = (WorkOrder) model.getAttribute("workOrder");
        assertEquals("Replaced the failed component and tested the repaired asset.",
                reviewed.getMaintenanceRecord().getRepairPerformed());
        assertEquals(LocalDate.of(2026, 12, 10), reviewed.getMaintenanceRecord().getMaintenanceDate());
        assertEquals(new BigDecimal("1275.50"), reviewed.getMaintenanceRecord().getCost());
        assertFalse(reviewed.getMaintenanceRecord().isVerified());
        verify(orders).findForComplaint(12L);
    }
}
