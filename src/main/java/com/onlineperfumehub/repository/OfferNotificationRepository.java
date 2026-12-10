package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.OfferNotification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OfferNotificationRepository
        extends JpaRepository<OfferNotification, Long> {

    List<OfferNotification>
    findTop20ByRecipientEmailIgnoreCaseOrderByIdDesc(
            String recipientEmail
    );

    long countByRecipientEmailIgnoreCaseAndReadFalse(
            String recipientEmail
    );

    Optional<OfferNotification>
    findByIdAndRecipientEmailIgnoreCase(
            Long id,
            String recipientEmail
    );
}