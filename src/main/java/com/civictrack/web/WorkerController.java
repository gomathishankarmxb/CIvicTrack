package com.civictrack.web;

import com.civictrack.service.CurrentUserService;
import com.civictrack.service.WorkOrderService;
import com.civictrack.web.form.CompletionForm;
import com.civictrack.web.form.ProgressForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class WorkerController {
    private final WorkOrderService orders;
    private final CurrentUserService currentUser;
    public WorkerController(WorkOrderService orders, CurrentUserService currentUser) {
        this.orders = orders;
        this.currentUser = currentUser;
    }

    @GetMapping("/worker/work-orders")
    public String list(Authentication authentication, Model model) {
        model.addAttribute("orders", orders.forWorker(currentUser.require(authentication)));
        return "maintenance/worker-list";
    }

    @GetMapping("/worker/work-orders/{id}")
    public String details(@PathVariable long id, Authentication authentication, Model model) {
        model.addAttribute("order", orders.requireForWorker(id, currentUser.require(authentication)));
        model.addAttribute("progressForm", new ProgressForm(""));
        model.addAttribute("completionForm", new CompletionForm("", BigDecimal.ZERO, LocalDate.now()));
        return "maintenance/worker-detail";
    }

    @PostMapping("/worker/work-orders/{id}/accept")
    public String accept(@PathVariable long id, Authentication authentication, RedirectAttributes flash) {
        orders.accept(id, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Work order accepted.");
        return "redirect:/worker/work-orders/" + id;
    }

    @PostMapping("/worker/work-orders/{id}/start")
    public String start(@PathVariable long id, Authentication authentication, RedirectAttributes flash) {
        orders.start(id, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Maintenance started.");
        return "redirect:/worker/work-orders/" + id;
    }

    @PostMapping("/worker/work-orders/{id}/progress")
    public String progress(@PathVariable long id, @Valid @ModelAttribute("progressForm") ProgressForm form,
                           BindingResult result, Authentication authentication, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("order", orders.requireForWorker(id, currentUser.require(authentication)));
            model.addAttribute("completionForm", new CompletionForm("", BigDecimal.ZERO, LocalDate.now()));
            return "maintenance/worker-detail";
        }
        orders.addProgress(id, form.note(), currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Progress note added to the work history.");
        return "redirect:/worker/work-orders/" + id;
    }

    @PostMapping("/worker/work-orders/{id}/complete")
    public String complete(@PathVariable long id, @Valid @ModelAttribute("completionForm") CompletionForm form,
                           BindingResult result, Authentication authentication, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("order", orders.requireForWorker(id, currentUser.require(authentication)));
            model.addAttribute("progressForm", new ProgressForm(""));
            return "maintenance/worker-detail";
        }
        orders.complete(id, form, currentUser.require(authentication));
        flash.addFlashAttribute("successMessage", "Work submitted for administrator verification.");
        return "redirect:/worker/work-orders/" + id;
    }
}
