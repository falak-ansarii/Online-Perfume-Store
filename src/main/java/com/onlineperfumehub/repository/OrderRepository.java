package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get all customer orders by email
    List<Order> findByEmailOrderByOrderDateDesc(String email);

    // Get all orders for admin
    List<Order> findAllByOrderByOrderDateDesc();

    // Get orders by order status
    List<Order> findByOrderStatusIgnoreCase(String orderStatus);

    // Get orders by payment status
    List<Order> findByPaymentStatusIgnoreCase(String paymentStatus);

    // Get a single order with its items
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findOrderWithItemsById(@Param("id") Long id);
}