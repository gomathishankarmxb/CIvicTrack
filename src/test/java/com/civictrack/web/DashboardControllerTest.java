package com.civictrack.web;

import com.civictrack.domain.WorkOrder;
import com.civictrack.service.AnalyticsService;
import com.civictrack.service.AssetService;
import com.civictrack.service.ComplaintService;
import com.civictrack.service.CurrentUserService;
import com.civictrack.service.ExpenseDashboardService;
import com.civictrack.service.UserAccountService;
import com.civictrack.service.WorkOrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.ui.ExtendedModelMap;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {
    @Mock AssetService assets;
    @Mock ComplaintService complaints;
    @Mock WorkOrderService orders;
    @Mock UserAccountService users;
    @Mock CurrentUserService currentUser;
    @Mock AnalyticsService analytics;
    @Mock ExpenseDashboardService expenses;

    @Test
    void administratorDashboardIncludesLivePendingVerificationCountAndRows() {
        WorkOrder awaitingReview = new WorkOrder();
        List<WorkOrder> pending = List.of(awaitingReview);
        when(orders.awaitingVerificationCount()).thenReturn(1L);
        when(orders.recentAwaitingVerification()).thenReturn(pending);
        when(complaints.criticalOpen()).thenReturn(List.of());
        when(complaints.recent()).thenReturn(List.of());
        when(analytics.chartData()).thenReturn(Map.of());

        DashboardController controller = new DashboardController(assets, complaints, orders, users,
                currentUser, analytics, expenses);
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("dashboard/admin", controller.admin(null, model));
        assertEquals(1L, model.getAttribute("pendingVerificationCount"));
        assertEquals(pending, model.getAttribute("pendingVerificationOrders"));
        assertEquals(0L, model.getAttribute("closedComplaints"));
        verify(orders).awaitingVerificationCount();
        verify(orders).recentAwaitingVerification();
    }
}
