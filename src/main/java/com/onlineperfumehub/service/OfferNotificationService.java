package com.onlineperfumehub.service;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.OfferNotification;
import com.onlineperfumehub.entity.User;

import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OfferNotificationService {

    private final OfferNotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public OfferNotificationService(
            OfferNotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public int notifyCustomersAboutNewOffer(Offer offer) {

        if (offer == null || !offer.isActive()) {
            return 0;
        }

        List<OfferNotification> notifications = new ArrayList<>();

        String offerTitle = offer.getTitle() == null
                ? "Special Offer"
                : offer.getTitle();

        String displayText = offer.getDisplayText() == null
                ? "Special offer available"
                : offer.getDisplayText();

        String message = "A new offer is available: "
                + offerTitle
                + ". "
                + displayText
                + ". Visit our Offers page to explore it.";

        if (offer.getOfferCode() != null
                && !offer.getOfferCode().isBlank()) {

            message += " Coupon code: " + offer.getOfferCode() + ".";
        }

        if (message.length() > 500) {
            message = message.substring(0, 500);
        }

        for (User user : userRepository.findAll()) {

            if (user.getEmail() == null
                    || user.getEmail().isBlank()) {
                continue;
            }

            String role = user.getRole() == null
                    ? ""
                    : String.valueOf(user.getRole());

            if ("ADMIN".equalsIgnoreCase(role)
                    || "ROLE_ADMIN".equalsIgnoreCase(role)) {
                continue;
            }

            OfferNotification notification = new OfferNotification();

            notification.setRecipientEmail(user.getEmail());

            notification.setOfferId(offer.getId());

            notification.setTitle("New Offer: " + offerTitle);

            notification.setMessage(message);

            notification.setRead(false);

            notifications.add(notification);
        }

        if (notifications.isEmpty()) {
            return 0;
        }

        notificationRepository.saveAll(notifications);

        return notifications.size();
    }
}