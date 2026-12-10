package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.UserRepository;
import com.onlineperfumehub.service.OrderService;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final OrderService orderService;

    public AdminController(
            UserRepository userRepository,
            OrderService orderService) {

        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    // ==========================================
    // ADMIN AUTHENTICATION HELPERS
    // ==========================================

    private User getLoggedInUser(HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {
            return (User) loggedInUser;
        }

        return null;
    }

    private boolean isAdmin(HttpSession session) {

        User user = getLoggedInUser(session);

        return user != null
                && user.getRole() != null
                && (user.getRole().equalsIgnoreCase("ADMIN")
                || user.getRole().equalsIgnoreCase("ROLE_ADMIN"));
    }

    private boolean isCustomerRecord(User user) {

        return user != null
                && (user.getRole() == null
                || (!user.getRole().equalsIgnoreCase("ADMIN")
                && !user.getRole().equalsIgnoreCase("ROLE_ADMIN")));
    }

    private boolean containsIgnoreCase(
            String value,
            String query) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(query.toLowerCase(Locale.ROOT));
    }

    private String getAdminName(HttpSession session) {

        User admin = getLoggedInUser(session);

        if (admin != null && admin.getFullName() != null) {
            return admin.getFullName();
        }

        return "Admin";
    }

    private void addAdminDetails(
            HttpSession session,
            Model model) {

        model.addAttribute("admin", getLoggedInUser(session));
        model.addAttribute("adminName", getAdminName(session));
    }

    // ==========================================
    // ADMIN DASHBOARD
    // URL: /admin
    // ==========================================

    @GetMapping("/admin")
    public String adminDashboard(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<User> allUsers = userRepository.findAll();

        long totalCustomers = allUsers.stream()
                .filter(this::isCustomerRecord)
                .count();

        List<Order> allOrders = orderService.getAllOrders();

        addAdminDetails(session, model);

        model.addAttribute("totalUsers", totalCustomers);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute(
                "recentOrders",
                allOrders.stream().limit(5).toList()
        );

        return "admin/admin-dashboard";
    }

    // ==========================================
    // DISPLAY AND SEARCH CUSTOMERS
    // URL: /admin/users
    // ==========================================

    @GetMapping("/admin/users")
    public String showUsers(
            @RequestParam(
                    name = "q",
                    required = false,
                    defaultValue = ""
            ) String query,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        String searchText = query.trim();

        List<User> customers = userRepository.findAll()
                .stream()
                .filter(this::isCustomerRecord)
                .filter(user -> {

                    if (searchText.isEmpty()) {
                        return true;
                    }

                    return containsIgnoreCase(
                                user.getFullName(), searchText)
                            || containsIgnoreCase(
                                user.getEmail(), searchText)
                            || containsIgnoreCase(
                                user.getPhone(), searchText);
                })
                .toList();

        addAdminDetails(session, model);

        model.addAttribute("customers", customers);
        model.addAttribute("q", searchText);
        model.addAttribute("totalUsers", customers.size());

        return "admin/users";
    }

    // ==========================================
    // CREATE CUSTOMER FORM
    // URL: /admin/users/new
    // ==========================================

    @GetMapping("/admin/users/new")
    public String showCreateUserForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        User user = new User();
        user.setRole("CUSTOMER");

        addAdminDetails(session, model);

        model.addAttribute("user", user);
        model.addAttribute("isEdit", false);

        return "admin/user-form";
    }

    // ==========================================
    // EDIT CUSTOMER FORM
    // URL: /admin/users/{id}/edit
    // ==========================================

    @GetMapping("/admin/users/{id}/edit")
    public String showEditUserForm(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        User user = userRepository.findById(id).orElse(null);

        if (user == null || !isCustomerRecord(user)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Customer record was not found."
            );

            return "redirect:/admin/users";
        }

        addAdminDetails(session, model);

        model.addAttribute("user", user);
        model.addAttribute("isEdit", true);

        return "admin/user-form";
    }

    // ==========================================
    // SAVE CUSTOMER
    // URL: POST /admin/users/save
    // ==========================================

    @PostMapping("/admin/users/save")
    public String saveUser(
            @ModelAttribute("user") User formUser,
            @RequestParam(
                    name = "newPassword",
                    required = false
            ) String newPassword,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        boolean editing = formUser.getId() != null;

        String fullName = formUser.getFullName() == null
                ? ""
                : formUser.getFullName().trim();

        String email = formUser.getEmail() == null
                ? ""
                : formUser.getEmail().trim();

        String phone = formUser.getPhone() == null
                ? ""
                : formUser.getPhone().trim();

        String address = formUser.getAddress() == null
                ? ""
                : formUser.getAddress().trim();

        if (fullName.isEmpty() || email.isEmpty()) {

            return showFormError(
                    formUser,
                    editing,
                    "Full name and email are required.",
                    session,
                    model
            );
        }

        if (!email.matches(
                "^[A-Za-z0-9._%+-]+@gmail\\.com$")) {

            return showFormError(
                    formUser,
                    editing,
                    "Please enter a valid Gmail address.",
                    session,
                    model
            );
        }

        User existingUser = null;

        if (editing) {

            existingUser = userRepository
                    .findById(formUser.getId())
                    .orElse(null);

            if (existingUser == null
                    || !isCustomerRecord(existingUser)) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Customer record was not found."
                );

                return "redirect:/admin/users";
            }
        }

        Long excludedId = editing
                ? existingUser.getId()
                : null;

        boolean emailExists = userRepository.findAll()
                .stream()
                .anyMatch(user ->
                        user.getEmail() != null
                        && user.getEmail().equalsIgnoreCase(email)
                        && !Objects.equals(
                                user.getId(),
                                excludedId
                        )
                );

        if (emailExists) {

            return showFormError(
                    formUser,
                    editing,
                    "This email address is already registered.",
                    session,
                    model
            );
        }

        if (!editing
                && (newPassword == null
                || newPassword.isBlank())) {

            return showFormError(
                    formUser,
                    false,
                    "Please enter a password for the new customer.",
                    session,
                    model
            );
        }

        User customer;

        if (editing) {
            customer = existingUser;
        } else {
            customer = new User();
            customer.setRole("CUSTOMER");
        }

        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(address);

        if (newPassword != null && !newPassword.isBlank()) {
            customer.setPassword(newPassword);
        }

        if (!editing) {
            customer.setRole("CUSTOMER");
        }

        userRepository.save(customer);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                editing
                        ? "Customer details updated successfully."
                        : "New customer created successfully."
        );

        return "redirect:/admin/users";
    }

    // ==========================================
    // DELETE CUSTOMER
    // URL: POST /admin/users/{id}/delete
    // ==========================================

    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        User user = userRepository.findById(id).orElse(null);

        if (user == null || !isCustomerRecord(user)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Customer record was not found."
            );

            return "redirect:/admin/users";
        }

        try {

            userRepository.delete(user);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Customer deleted successfully."
            );

        } catch (Exception exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Customer could not be deleted. "
                    + "Check whether an order or another record "
                    + "is linked to this customer."
            );
        }

        return "redirect:/admin/users";
    }

    // ==========================================
    // DISPLAY ALL ORDERS
    // URL: /admin/orders
    // ==========================================

    @GetMapping("/admin/orders")
    public String showOrders(
            @RequestParam(
                    name = "q",
                    required = false,
                    defaultValue = ""
            ) String query,
            @RequestParam(
                    name = "status",
                    required = false,
                    defaultValue = ""
            ) String status,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        String searchText = query.trim();
        String selectedStatus = status.trim();

        List<Order> orders = orderService.getAllOrders()
                .stream()
                .filter(order -> {

                    if (searchText.isEmpty()) {
                        return true;
                    }

                    return String.valueOf(order.getId())
                                    .contains(searchText)
                            || containsIgnoreCase(
                                    order.getCustomerName(), searchText)
                            || containsIgnoreCase(
                                    order.getEmail(), searchText)
                            || containsIgnoreCase(
                                    order.getPhone(), searchText);
                })
                .filter(order ->
                        selectedStatus.isEmpty()
                        || (order.getOrderStatus() != null
                        && order.getOrderStatus()
                                .equalsIgnoreCase(selectedStatus))
                )
                .toList();

        addAdminDetails(session, model);

        model.addAttribute("orders", orders);
        model.addAttribute("q", searchText);
        model.addAttribute("selectedStatus", selectedStatus);
        model.addAttribute("totalOrders", orders.size());

        model.addAttribute(
                "orderStatuses",
                List.of(
                        "PLACED",
                        "CONFIRMED",
                        "PROCESSING",
                        "SHIPPED",
                        "OUT_FOR_DELIVERY",
                        "DELIVERED",
                        "CANCELLED"
                )
        );

        return "admin/orders";
    }

    // ==========================================
    // DISPLAY ORDER DETAILS
    // URL: /admin/orders/{id}
    // ==========================================

    @GetMapping("/admin/orders/{id}")
    public String showOrderDetails(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            Order order = orderService.getOrderById(id);

            addAdminDetails(session, model);

            model.addAttribute("order", order);

            model.addAttribute(
                    "orderStatuses",
                    List.of(
                            "PLACED",
                            "CONFIRMED",
                            "PROCESSING",
                            "SHIPPED",
                            "OUT_FOR_DELIVERY",
                            "DELIVERED",
                            "CANCELLED"
                    )
            );

            model.addAttribute(
                    "paymentStatuses",
                    List.of(
                            "PENDING",
                            "SUCCESS",
                            "FAILED",
                            "REFUNDED"
                    )
            );

            return "admin/order-details";

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Order not found."
            );

            return "redirect:/admin/orders";
        }
    }

    // ==========================================
    // UPDATE ORDER STATUS
    // URL: POST /admin/orders/{id}/status
    // ==========================================

    @PostMapping("/admin/orders/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam("orderStatus") String orderStatus,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            orderService.updateOrderStatus(id, orderStatus);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Order status updated successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/orders/" + id;
    }

    // ==========================================
    // UPDATE PAYMENT STATUS
    // URL: POST /admin/orders/{id}/payment-status
    // ==========================================

    @PostMapping("/admin/orders/{id}/payment-status")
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

        return "redirect:/admin/orders/" + id;
    }

    // ==========================================
    // DELETE ORDER
    // URL: POST /admin/orders/{id}/delete
    // ==========================================

    @PostMapping("/admin/orders/{id}/delete")
    public String deleteOrder(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            orderService.deleteOrder(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Order deleted successfully."
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/orders";
    }

    // ==========================================
    // CUSTOMER FORM ERROR HELPER
    // ==========================================

    private String showFormError(
            User user,
            boolean editing,
            String error,
            HttpSession session,
            Model model) {

        addAdminDetails(session, model);

        model.addAttribute("user", user);
        model.addAttribute("isEdit", editing);
        model.addAttribute("error", error);

        return "admin/user-form";
    }
  
    @GetMapping("/admin/track-orders")
    public String trackOrders(
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "status", required = false, defaultValue = "") String status,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        String searchText = query.trim();
        String selectedStatus = status.trim();

        List<Order> orders = orderService.getAllOrders()
                .stream()
                .filter(order -> searchText.isEmpty()
                        || String.valueOf(order.getId()).contains(searchText)
                        || containsIgnoreCase(order.getCustomerName(), searchText)
                        || containsIgnoreCase(order.getEmail(), searchText)
                        || containsIgnoreCase(order.getPhone(), searchText))
                .filter(order -> selectedStatus.isEmpty()
                        || (order.getOrderStatus() != null
                        && order.getOrderStatus().equalsIgnoreCase(selectedStatus)))
                .toList();

        addAdminDetails(session, model);

        model.addAttribute("orders", orders);
        model.addAttribute("q", searchText);
        model.addAttribute("selectedStatus", selectedStatus);
        model.addAttribute("totalOrders", orders.size());

        model.addAttribute("orderStatuses", List.of(
                "PLACED",
                "CONFIRMED",
                "PROCESSING",
                "SHIPPED",
                "OUT_FOR_DELIVERY",
                "DELIVERED",
                "CANCELLED"
        ));

        return "admin/track-orders";
    }
    

}