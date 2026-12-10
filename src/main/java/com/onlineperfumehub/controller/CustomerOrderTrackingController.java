package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.service.OrderService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class CustomerOrderTrackingController {

    private final OrderService orderService;

    public CustomerOrderTrackingController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ==========================================
    // CUSTOMER ORDER TRACKING
    // URL: /orders/{id}/track
    // ==========================================

    @GetMapping("/orders/{id}/track")
    public String trackOrder(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        // Check customer login

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return "redirect:/login?returnTo=/orders";
        }

        User user = (User) loggedInUser;

        // Admin cannot use customer tracking page

        if ("ADMIN".equalsIgnoreCase(user.getRole())
                || "ROLE_ADMIN".equalsIgnoreCase(user.getRole())) {

            return "redirect:/admin";
        }

        try {

            // Fetch order from database

            Order order = orderService.getOrderById(id);

            // Customer can only track their own order

            if (order.getEmail() == null
                    || user.getEmail() == null
                    || !order.getEmail().trim()
                            .equalsIgnoreCase(user.getEmail().trim())) {

                return "redirect:/orders";
            }

            // Tracking stages

            List<String> trackingStatuses = List.of(
                    "PLACED",
                    "CONFIRMED",
                    "PROCESSING",
                    "SHIPPED",
                    "OUT_FOR_DELIVERY",
                    "DELIVERED"
            );

            String currentStatus = order.getOrderStatus();

            boolean isCancelled = currentStatus != null
                    && currentStatus.equalsIgnoreCase("CANCELLED");

            int currentStep = -1;

            if (currentStatus != null) {

                for (int i = 0; i < trackingStatuses.size(); i++) {

                    if (trackingStatuses.get(i)
                            .equalsIgnoreCase(currentStatus)) {

                        currentStep = i;
                        break;
                    }
                }
            }

            // Send data to tracking page

            model.addAttribute("order", order);
            model.addAttribute("user", user);
            model.addAttribute("loggedInUser", user);

            model.addAttribute("trackingStatuses", trackingStatuses);
            model.addAttribute("currentStep", currentStep);
            model.addAttribute("isCancelled", isCancelled);

            return "customer/track-order";

        } catch (IllegalArgumentException exception) {

            return "customer/order-not-found";
        }
    }
}