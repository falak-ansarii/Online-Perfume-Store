package com.onlineperfumehub.service;

import com.onlineperfumehub.entity.Order;
import com.onlineperfumehub.entity.OrderItem;
import com.onlineperfumehub.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // PLACE NEW ORDER
    @Transactional
    public Order placeOrder(Order order, List<OrderItem> items) {

        if (order == null) {
            throw new IllegalArgumentException("Order details are required.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        if (order.getCustomerName() == null
                || order.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }

        if (order.getEmail() == null || order.getEmail().isBlank()) {
            throw new IllegalArgumentException("Customer email is required.");
        }

        if (order.getAddress() == null || order.getAddress().isBlank()) {
            throw new IllegalArgumentException("Delivery address is required.");
        }

        if (order.getPaymentMethod() == null
                || order.getPaymentMethod().isBlank()) {
            throw new IllegalArgumentException("Payment method is required.");
        }

        String paymentMethod = order.getPaymentMethod()
                .trim().toUpperCase(Locale.ROOT);

        if (!paymentMethod.equals("COD") && !paymentMethod.equals("UPI")) {
            throw new IllegalArgumentException("Invalid payment method.");
        }

        double subtotal = 0;

        for (OrderItem item : items) {

            if (item == null) {
                throw new IllegalArgumentException("Invalid cart item.");
            }

            if (item.getProductName() == null
                    || item.getProductName().isBlank()) {
                throw new IllegalArgumentException("Product name is required.");
            }

            if (item.getQuantity() <= 0 || item.getQuantity() > 50) {
                throw new IllegalArgumentException("Invalid product quantity.");
            }

            if (item.getPrice() <= 0
                    || Double.isNaN(item.getPrice())
                    || Double.isInfinite(item.getPrice())
                    || item.getPrice() > 1000000) {
                throw new IllegalArgumentException("Invalid product price.");
            }

            subtotal += item.getPrice() * item.getQuantity();

            if (Double.isNaN(subtotal) || Double.isInfinite(subtotal)) {
                throw new IllegalArgumentException("Invalid order subtotal.");
            }
        }

        double discount = order.getDiscount();

        if (Double.isNaN(discount)
                || Double.isInfinite(discount)
                || discount < 0
                || discount > subtotal) {
            throw new IllegalArgumentException("Invalid discount amount.");
        }

        double totalAmount = subtotal - discount;

        if (totalAmount <= 0
                || Double.isNaN(totalAmount)
                || Double.isInfinite(totalAmount)) {
            throw new IllegalArgumentException("Invalid order total.");
        }

        order.setPaymentMethod(paymentMethod);
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setTotalAmount(totalAmount);

        if (order.getOrderStatus() == null
                || order.getOrderStatus().isBlank()) {
            order.setOrderStatus("PLACED");
        } else {
            order.setOrderStatus(
                    order.getOrderStatus().trim().toUpperCase(Locale.ROOT)
            );
        }

        if (order.getPaymentStatus() == null
                || order.getPaymentStatus().isBlank()) {
            order.setPaymentStatus("PENDING");
        } else {
            order.setPaymentStatus(
                    order.getPaymentStatus().trim().toUpperCase(Locale.ROOT)
            );
        }

        order.getItems().clear();

        for (OrderItem item : items) {
            order.addItem(item);
        }

        return orderRepository.save(order);
    }

    // GET ALL ORDERS
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    // GET CUSTOMER ORDERS
    @Transactional(readOnly = true)
    public List<Order> getCustomerOrders(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Customer email is required.");
        }

        return orderRepository.findByEmailOrderByOrderDateDesc(email.trim());
    }

    // GET ORDER BY ID
    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        return orderRepository.findOrderWithItemsById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found."));
    }

    // UPDATE ORDER STATUS
    @Transactional
    public Order updateOrderStatus(Long id, String status) {

        List<String> allowedStatuses = List.of(
                "PLACED",
                "CONFIRMED",
                "PROCESSING",
                "SHIPPED",
                "OUT_FOR_DELIVERY",
                "DELIVERED",
                "CANCELLED"
        );

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Order status is required.");
        }

        String normalizedStatus = status.trim()
                .toUpperCase(Locale.ROOT);

        if (!allowedStatuses.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid order status.");
        }

        Order order = getOrderById(id);
        order.setOrderStatus(normalizedStatus);

        return orderRepository.save(order);
    }

    // UPDATE PAYMENT STATUS
    @Transactional
    public Order updatePaymentStatus(Long id, String paymentStatus) {

        List<String> allowedPaymentStatuses = List.of(
                "PENDING",
                "SUCCESS",
                "PAID",
                "FAILED",
                "REFUNDED"
        );

        if (paymentStatus == null || paymentStatus.isBlank()) {
            throw new IllegalArgumentException("Payment status is required.");
        }

        String normalizedStatus = paymentStatus.trim()
                .toUpperCase(Locale.ROOT);

        if (normalizedStatus.equals("PAID")) {
            normalizedStatus = "SUCCESS";
        }

        if (!allowedPaymentStatuses.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid payment status.");
        }

        Order order = getOrderById(id);
        order.setPaymentStatus(normalizedStatus);

        return orderRepository.save(order);
    }

    // DELETE ORDER
    @Transactional
    public void deleteOrder(Long id) {

        if (id == null || !orderRepository.existsById(id)) {
            throw new IllegalArgumentException("Order not found.");
        }

        orderRepository.deleteById(id);
    }
}