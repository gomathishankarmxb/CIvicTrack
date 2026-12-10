package com.civictrack.web;

import com.civictrack.config.SecurityConfig;
import com.civictrack.domain.AppUser;
import com.civictrack.domain.Asset;
import com.civictrack.domain.Complaint;
import com.civictrack.domain.ComplaintSeverity;
import com.civictrack.domain.MaintenanceRecord;
import com.civictrack.domain.UserRole;
import com.civictrack.domain.WorkOrder;
import com.civictrack.domain.WorkOrderStatus;
import com.civictrack.repository.UserRepository;
import com.civictrack.service.WorkOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(AdminWorkOrderController.class)
@Import(SecurityConfig.class)
class AdminWorkOrderControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean WorkOrderService orders;
    @MockitoBean UserRepository users;

    @Test
    void administratorCanOpenThePendingVerificationQueue() throws Exception {
        Asset asset = new Asset();
        asset.setName("Demonstration Road");
        Complaint complaint = new Complaint();
        complaint.setComplaintCode("CMP-DEMO-100");
        complaint.setDescription("A damaged demonstration road needs repair.");
        AppUser worker = new AppUser("worker@example.test", "unused", "Sam Worker", null, UserRole.WORKER);
        WorkOrder order = new WorkOrder();
        order.setWorkOrderCode("WO-DEMO-100");
        order.setAsset(asset);
        order.setComplaint(complaint);
        order.setWorker(worker);
        order.setPriority(ComplaintSeverity.HIGH);
        order.setStatus(WorkOrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        MaintenanceRecord record = new MaintenanceRecord();
        record.setVerified(false);
        order.setMaintenanceRecord(record);
        List<WorkOrder> pending = List.of(order);
        when(orders.awaitingVerification()).thenReturn(pending);

        mvc.perform(get("/admin/work-orders")
                        .param("pendingVerification", "true")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("maintenance/admin-list"))
                .andExpect(model().attribute("pendingVerification", true))
                .andExpect(model().attribute("orders", pending))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Awaiting verification")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("WO-DEMO-100")));

        verify(orders).awaitingVerification();
    }

    @Test
    void workerCannotOpenTheAdministratorVerificationQueue() throws Exception {
        mvc.perform(get("/admin/work-orders")
                        .param("pendingVerification", "true")
                        .with(user("worker").roles("WORKER")))
                .andExpect(status().isForbidden());
    }
}
