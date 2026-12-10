package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.service.OrderService;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminPaymentController {

    private final OrderService orderService;

    public AdminPaymentController(OrderService orderService) {
        this.orderService = orderService;
    }

    private boolean isAdmin(HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User user)) {
            return false;
        }

        return user.getRole() != null
                && (user.getRole().equalsIgnoreCase("ADMIN")
                || user.getRole().equalsIgnoreCase("ROLE_ADMIN"));
    }

    @GetMapping("/admin/payments")
    public String showPayments(
            @RequestParam(name = "q", required = false, defaultValue = "")
            String query,
            @RequestParam(name = "status", required = false, defaultValue = "")
            String status,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        String search = query.trim();
        String selectedStatus = status.trim();

        List<Order> payments = orderService.getAllOrders()
                .stream()
                .filter(order -> {

                    if (search.isEmpty()) {
                        return true;
                    }

                    return String.valueOf(order.getId()).contains(search)
                            || contains(order.getCustomerName(), search)
                            || contains(order.getEmail(), search)
                            || contains(order.getPaymentMethod(), search);
                })
                .filter(order ->
                        selectedStatus.isEmpty()
                        || (order.getPaymentStatus() != null
                        && order.getPaymentStatus()
                                .equalsIgnoreCase(selectedStatus)))
                .toList();

        Object admin = session.getAttribute("loggedInUser");

        model.addAttribute("admin", admin);
        model.addAttribute("payments", payments);
        model.addAttribute("q", search);
        model.addAttribute("selectedStatus", selectedStatus);

        model.addAttribute(
                "paymentStatuses",
                List.of("PENDING", "SUCCESS", "FAILED", "REFUNDED")
        );

        model.addAttribute(
                "totalPayments",
                payments.size()
        );

        return "admin/payments";
    }

    @PostMapping("/admin/payments/{id}/status")
    public String updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam("paymentStatus") String paymentStatus,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            orderService.updatePaymentStatus(id, paymentStatus);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Payment status updated successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/payments";
    }

    private boolean contains(String value, String search) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(search.toLowerCase(Locale.ROOT));
    }
}