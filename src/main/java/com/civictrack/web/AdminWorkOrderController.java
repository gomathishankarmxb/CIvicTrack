package com.civictrack.web;

import com.civictrack.service.WorkOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminWorkOrderController {
    private final WorkOrderService orders;
    public AdminWorkOrderController(WorkOrderService orders) { this.orders = orders; }
    @GetMapping("/admin/work-orders")
    public String list(@RequestParam(defaultValue = "false") boolean pendingVerification, Model model) {
        model.addAttribute("orders", pendingVerification ? orders.awaitingVerification() : orders.all());
        model.addAttribute("pendingVerification", pendingVerification);
        return "maintenance/admin-list";
    }
}
