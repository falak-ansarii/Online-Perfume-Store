package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.Perfume;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PerfumeRepository extends JpaRepository<Perfume, Long> {

    boolean existsByNameIgnoreCaseAndBrandIgnoreCaseAndCategoryIgnoreCase(
            String name,
            String brand,
            String category
    );

}