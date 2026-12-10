package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.GiftProduct;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GiftProductRepository
        extends JpaRepository<GiftProduct, Long> {

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCase(
            String name,
            String category
    );

}