package com.onlineperfumehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.onlineperfumehub.entity.PerfumeIngredientInfo;

@Repository
public interface PerfumeIngredientInfoRepository
        extends JpaRepository<PerfumeIngredientInfo, Long> {

    Optional<PerfumeIngredientInfo> findByPerfumeNameIgnoreCase(
            String perfumeName
    );

    List<PerfumeIngredientInfo> findByVerificationStatus(
            String verificationStatus
    );

    List<PerfumeIngredientInfo> findByPerfumeNameContainingIgnoreCase(
            String perfumeName
    );

}