package com.civictrack.web;

import com.civictrack.service.WorkOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminWorkOrderController {
    private final WorkOrderService orders;
    public AdminWorkOrderController(WorkOrderService orders) { this.orders = orders; }
    @GetMapping("/admin/work-orders")
    public String list(Model model) {
        model.addAttribute("orders", orders.all());
        return "maintenance/admin-list";
    }
}
