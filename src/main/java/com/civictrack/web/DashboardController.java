package com.civictrack.web;

import com.civictrack.domain.AssetCondition;
import com.civictrack.domain.ComplaintStatus;
import com.civictrack.domain.WorkOrderStatus;
import com.civictrack.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;

@Controller
public class DashboardController {
    private final AssetService assets;
    private final ComplaintService complaints;
    private final WorkOrderService orders;
    private final UserAccountService users;
    private final CurrentUserService currentUser;
    private final AnalyticsService analytics;
    private final ExpenseDashboardService expenses;

    public DashboardController(AssetService assets, ComplaintService complaints, WorkOrderService orders,
                               UserAccountService users, CurrentUserService currentUser,
                               AnalyticsService analytics, ExpenseDashboardService expenses) {
        this.assets = assets;
        this.complaints = complaints;
        this.orders = orders;
        this.users = users;
        this.currentUser = currentUser;
        this.analytics = analytics;
        this.expenses = expenses;
    }

    @GetMapping("/admin/dashboard")
    public String admin(Authentication authentication, Model model) {
        model.addAttribute("totalAssets", assets.totalCount());
        model.addAttribute("operationalAssets", assets.countCondition(AssetCondition.OPERATIONAL));
        model.addAttribute("damagedAssets", assets.countCondition(AssetCondition.DAMAGED));
        model.addAttribute("inspectionAssets", assets.countCondition(AssetCondition.NEEDS_INSPECTION));
        model.addAttribute("totalComplaints", complaints.totalCount());
        model.addAttribute("pendingComplaints", complaints.count(ComplaintStatus.REPORTED) + complaints.count(ComplaintStatus.UNDER_VERIFICATION));
        model.addAttribute("inProgressOrders", orders.inProgressCount());
        model.addAttribute("closedComplaints", complaints.count(ComplaintStatus.CLOSED));
        model.addAttribute("pendingVerificationCount", orders.awaitingVerificationCount());
        model.addAttribute("pendingVerificationOrders", orders.recentAwaitingVerification());
        model.addAttribute("workerCount", users.registeredWorkerCount());
        model.addAttribute("expenseSummary", expenses.summary());
        model.addAttribute("overdueOrders", orders.overdueCount());
        model.addAttribute("criticalComplaints", complaints.criticalOpen());
        model.addAttribute("criticalCount", complaints.criticalOpenCount());
        model.addAttribute("recentComplaints", complaints.recent());
        model.addAttribute("updatedAt", LocalDateTime.now());
        model.addAttribute("charts", analytics.chartData());
        return "dashboard/admin";
    }

    @GetMapping("/worker/dashboard")
    public String worker(Authentication authentication, Model model) {
        var worker = currentUser.require(authentication);
        model.addAttribute("worker", worker);
        model.addAttribute("assignedCount", orders.workerCount(worker, WorkOrderStatus.ASSIGNED));
        model.addAttribute("activeCount", orders.workerCount(worker, WorkOrderStatus.ACCEPTED) + orders.workerCount(worker, WorkOrderStatus.IN_PROGRESS));
        model.addAttribute("completedCount", orders.workerCount(worker, WorkOrderStatus.COMPLETED));
        model.addAttribute("tasks", orders.workerDashboard(worker));
        return "dashboard/worker";
    }

    @GetMapping("/citizen/dashboard")
    public String citizen(Authentication authentication, Model model) {
        var citizen = currentUser.require(authentication);
        var items = complaints.forCitizen(citizen);
        model.addAttribute("complaints", items.stream().limit(6).toList());
        model.addAttribute("totalComplaints", items.size());
        model.addAttribute("openComplaints", items.stream().filter(c -> c.getStatus() != ComplaintStatus.CLOSED && c.getStatus() != ComplaintStatus.REJECTED).count());
        model.addAttribute("resolvedComplaints", items.stream().filter(c -> c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED).count());
        return "dashboard/citizen";
    }
}
