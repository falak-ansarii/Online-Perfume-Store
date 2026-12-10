package com.onlineperfumehub.controller;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.OrderItem;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.OfferRepository;
import com.onlineperfumehub.repository.OrderRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class CheckoutController {

    private final OrderRepository orderRepository;
    private final OfferRepository offerRepository;
    private final ObjectMapper objectMapper;

    public CheckoutController(
            OrderRepository orderRepository,
            OfferRepository offerRepository) {

        this.orderRepository = orderRepository;
        this.offerRepository = offerRepository;
        this.objectMapper = new ObjectMapper();
    }

    // =========================================
    // OPEN CHECKOUT PAGE
    // =========================================

    @GetMapping("/checkout")
    public String checkoutPage(
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login?returnTo=/checkout";
        }

        if (Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            return "redirect:/admin";
        }

        model.addAttribute("user", user);

        return "customer/checkout";
    }

    // =========================================
    // PLACE ORDER
    // =========================================

    @PostMapping("/checkout/place")
    public String placeOrder(
            @RequestParam("customerName") String customerName,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            @RequestParam("paymentMethod") String paymentMethod,
            @RequestParam("cartJson") String cartJson,
            @RequestParam(value = "couponCode", required = false, defaultValue = "")
            String couponCode,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login?returnTo=/checkout";
        }

        if (Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            return "redirect:/admin";
        }

        try {

            // CUSTOMER VALIDATION

            if (customerName == null
                    || customerName.trim().length() < 2
                    || customerName.trim().length() > 100
                    || phone == null
                    || !phone.trim().matches("[0-9]{10}")
                    || address == null
                    || address.trim().length() < 10
                    || address.trim().length() > 1000) {

                return showCheckoutError(
                        model,
                        user,
                        "Please enter your name, valid 10-digit phone number and complete address."
                );
            }

            // PAYMENT METHOD VALIDATION

            String selectedPaymentMethod =
                    paymentMethod == null
                            ? ""
                            : paymentMethod.trim().toUpperCase(Locale.ROOT);

            if (!isSupportedPaymentMethod(selectedPaymentMethod)) {

                return showCheckoutError(
                        model,
                        user,
                        "Please select a valid payment method."
                );
            }

            // CART VALIDATION

            if (cartJson == null || cartJson.isBlank()) {

                return showCheckoutError(
                        model,
                        user,
                        "Your cart is empty."
                );
            }

            JsonNode cart = objectMapper.readTree(cartJson);

            if (cart == null
                    || !cart.isArray()
                    || cart.isEmpty()
                    || cart.size() > 100) {

                return showCheckoutError(
                        model,
                        user,
                        "Your cart is empty or contains too many items."
                );
            }

            // CREATE ORDER

            Order order = new Order();

            order.setCustomerName(customerName.trim());
            order.setEmail(user.getEmail());
            order.setPhone(phone.trim());
            order.setAddress(address.trim());

            // SAVE ACTUAL SELECTED PAYMENT METHOD

            order.setPaymentMethod(selectedPaymentMethod);

            order.setPaymentStatus("PENDING");
            order.setOrderStatus("PLACED");

            double subtotal = 0.0;
            double perfumeSubtotal = 0.0;

            // PROCESS CART ITEMS

            for (JsonNode item : cart) {

                String productName =
                        item.path("name")
                                .asText(item.path("productName").asText(""))
                                .trim();

                String category =
                        item.path("category")
                                .asText(item.path("type").asText("Product"));

                String image = item.path("image").asText("");

                JsonNode priceNode = item.path("price");
                JsonNode quantityNode = item.path("quantity");

                if (productName.isBlank()
                        || productName.length() > 200
                        || !priceNode.isNumber()
                        || !quantityNode.isIntegralNumber()
                        || !quantityNode.canConvertToInt()) {

                    return showCheckoutError(
                            model,
                            user,
                            "Invalid product information in your cart."
                    );
                }

                double price = priceNode.asDouble();
                int quantity = quantityNode.asInt();

                if (!Double.isFinite(price)
                        || price <= 0
                        || price > 1000000
                        || quantity < 1
                        || quantity > 50) {

                    return showCheckoutError(
                            model,
                            user,
                            "Invalid product information in your cart."
                    );
                }

                OrderItem orderItem = new OrderItem();

                orderItem.setProductName(productName);
                orderItem.setCategory(category);
                orderItem.setImage(image);
                orderItem.setPrice(price);
                orderItem.setQuantity(quantity);

                order.addItem(orderItem);

                double lineTotal = price * quantity;

                subtotal += lineTotal;

                if (isPerfume(
                        category,
                        item.path("type").asText(""),
                        productName)) {

                    perfumeSubtotal += lineTotal;
                }

                if (!Double.isFinite(subtotal)
                        || subtotal > 100000000) {

                    return showCheckoutError(
                            model,
                            user,
                            "Invalid order total."
                    );
                }
            }

            if (subtotal <= 0) {

                return showCheckoutError(
                        model,
                        user,
                        "Unable to calculate the order total."
                );
            }

            // COUPON VALIDATION

            double discount = 0.0;

            String normalizedCode =
                    couponCode == null
                            ? ""
                            : couponCode.trim().toUpperCase(Locale.ROOT);

            if (!normalizedCode.isBlank()) {

                Offer offer = offerRepository
                        .findByActiveTrueOrderByIdDesc()
                        .stream()
                        .filter(o ->
                                o.getOfferCode() != null
                                && o.getOfferCode()
                                .trim()
                                .equalsIgnoreCase(normalizedCode))
                        .findFirst()
                        .orElse(null);

                if (offer == null) {

                    return showCheckoutError(
                            model,
                            user,
                            "This coupon is no longer active. Please apply another offer."
                    );
                }

                double rate = extractDiscountRate(offer);

                if (rate <= 0
                        || rate > 100
                        || perfumeSubtotal <= 0) {

                    return showCheckoutError(
                            model,
                            user,
                            "This coupon is not applicable to the products in your cart."
                    );
                }

                discount = Math.round(perfumeSubtotal * rate) / 100.0;

                discount = Math.min(discount, subtotal);

                order.setCouponCode(normalizedCode);

            } else {

                order.setCouponCode(null);
            }

            // FINAL AMOUNT

            double total =
                    Math.round((subtotal - discount) * 100.0) / 100.0;

            if (!Double.isFinite(total) || total <= 0) {

                return showCheckoutError(
                        model,
                        user,
                        "Invalid final order amount."
                );
            }

            order.setSubtotal(subtotal);
            order.setDiscount(discount);
            order.setTotalAmount(total);

            // SAVE COMPLETE ORDER IN DATABASE

            Order savedOrder = orderRepository.save(order);

            // COD DOES NOT NEED ONLINE PAYMENT PAGE

            if ("COD".equals(selectedPaymentMethod)) {

                return "redirect:/order-confirmation/"
                        + savedOrder.getId();
            }

            // ALL OTHER METHODS OPEN PAYMENT PAGE

            return "redirect:/payment/"
                    + savedOrder.getId();

        } catch (Exception e) {

            e.printStackTrace();

            return showCheckoutError(
                    model,
                    user,
                    "Unable to place your order. Please check your cart and try again."
            );
        }
    }

    // =========================================
    // PERFUME CHECK
    // =========================================

    private boolean isPerfume(
            String category,
            String type,
            String name) {

        String value =
                ((category == null ? "" : category)
                + " "
                + (type == null ? "" : type)
                + " "
                + (name == null ? "" : name))
                .toLowerCase(Locale.ROOT);

        return value.contains("perfume")
                || value.contains("fragrance")
                || value.contains("oud")
                || value.contains("floral")
                || value.contains("unisex")
                || value.contains("women")
                || value.contains("men");
    }

    // =========================================
    // DISCOUNT RATE
    // =========================================

    private double extractDiscountRate(Offer offer) {

        String source = String.join(
                " ",
                safe(offer.getDisplayText()),
                safe(offer.getTitle()),
                safe(offer.getDescription())
        );

        Matcher matcher =
                Pattern.compile("(?i)(\\d{1,3}(?:\\.\\d+)?)\\s*%?")
                        .matcher(source);

        while (matcher.find()) {

            try {

                double value =
                        Double.parseDouble(matcher.group(1));

                if (value > 0 && value <= 100) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
            }
        }

        return 0;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    // =========================================
    // CHECK PAYMENT METHODS
    // =========================================

    private boolean isSupportedPaymentMethod(String method) {

        return "COD".equals(method)
                || isOnlinePaymentMethod(method);
    }

    private boolean isOnlinePaymentMethod(String method) {

        if (method == null) {
            return false;
        }

        String value = method.trim().toUpperCase(Locale.ROOT);

        return value.equals("UPI")
                || value.equals("QR")
                || value.equals("DEBIT_CARD")
                || value.equals("CREDIT_CARD")
                || value.equals("NET_BANKING");
    }

    // =========================================
    // CHECKOUT ERROR
    // =========================================

    private String showCheckoutError(
            Model model,
            User user,
            String message) {

        model.addAttribute("user", user);
        model.addAttribute("error", message);

        return "customer/checkout";
    }

    // =========================================
    // PAYMENT PAGE
    // =========================================

    @GetMapping("/payment/{id}")
    public String paymentPage(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login?returnTo=/checkout";
        }

        if (Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            return "redirect:/admin";
        }

        Order order = orderRepository
                .findOrderWithItemsById(id)
                .orElse(null);

        if (order == null) {
            return "redirect:/orders";
        }

        if (!ownsOrder(order, user)) {
            return "redirect:/dashboard";
        }

        if (!isOnlinePaymentMethod(order.getPaymentMethod())) {
            return "redirect:/order-confirmation/" + id;
        }

        if ("SUCCESS".equalsIgnoreCase(order.getPaymentStatus())) {
            return "redirect:/order-confirmation/" + id;
        }

        model.addAttribute("user", user);
        model.addAttribute("order", order);

        return "customer/payment";
    }

    // =========================================
    // DEMO PAYMENT CONFIRMATION
    // =========================================

    @PostMapping("/payment/demo-success/{id}")
    public String completeDemoPayment(
            @PathVariable Long id,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login?returnTo=/checkout";
        }

        if (Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            return "redirect:/admin";
        }

        Order order = orderRepository
                .findOrderWithItemsById(id)
                .orElse(null);

        if (order == null) {
            return "redirect:/orders";
        }

        if (!ownsOrder(order, user)) {
            return "redirect:/dashboard";
        }

        if (!isOnlinePaymentMethod(order.getPaymentMethod())) {
            return "redirect:/order-confirmation/" + id;
        }

        if (!"SUCCESS".equalsIgnoreCase(order.getPaymentStatus())) {

            order.setPaymentStatus("SUCCESS");

            // SAVE UPDATED PAYMENT STATUS

            orderRepository.save(order);
        }

        return "redirect:/order-confirmation/" + id;
    }

    // =========================================
    // ORDER CONFIRMATION
    // =========================================

    @GetMapping("/order-confirmation/{id}")
    public String orderConfirmation(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        if (Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            return "redirect:/admin";
        }

        Order order = orderRepository
                .findOrderWithItemsById(id)
                .orElse(null);

        if (order == null) {
            return "redirect:/orders";
        }

        if (!ownsOrder(order, user)) {
            return "redirect:/dashboard";
        }

        if (isOnlinePaymentMethod(order.getPaymentMethod())
                && !"SUCCESS".equalsIgnoreCase(order.getPaymentStatus())) {

            return "redirect:/payment/" + id;
        }

        model.addAttribute("order", order);

        return "customer/order-confirmation";
    }

    // =========================================
    // RECEIPT
    // =========================================

    @GetMapping("/receipt/{id}")
    public String receipt(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        Order order = orderRepository
                .findOrderWithItemsById(id)
                .orElse(null);

        if (order == null) {
            return "redirect:/orders";
        }

        boolean isAdmin = Boolean.TRUE.equals(
                session.getAttribute("isAdmin")
        );

        if (!isAdmin && !ownsOrder(order, user)) {
            return "redirect:/dashboard";
        }

        if (isOnlinePaymentMethod(order.getPaymentMethod())
                && !"SUCCESS".equalsIgnoreCase(order.getPaymentStatus())) {

            return "redirect:/payment/" + id;
        }

        model.addAttribute("order", order);

        return "customer/receipt";
    }

    // =========================================
    // CHECK ORDER OWNER
    // =========================================

    private boolean ownsOrder(Order order, User user) {

        return order.getEmail() != null
                && user.getEmail() != null
                && order.getEmail().equalsIgnoreCase(user.getEmail());
    }
}