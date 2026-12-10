package com.onlineperfumehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineperfumehub.entity.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

}