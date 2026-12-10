package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.OfferNotification;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.OfferRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class CustomerNotificationController {

    private final OfferNotificationRepository notificationRepository;
    private final OfferRepository offerRepository;

    public CustomerNotificationController(
            OfferNotificationRepository notificationRepository,
            OfferRepository offerRepository) {

        this.notificationRepository = notificationRepository;
        this.offerRepository = offerRepository;
    }

    /*
     * CUSTOMER NOTIFICATIONS
     *
     * Returns customer notifications with the latest offer details.
     * This API is used by the Dashboard bell and Offers page bell.
     */

    @GetMapping("/api/customer-notifications")
    public ResponseEntity<Map<String, Object>> getNotifications(
            HttpSession session) {

        Object sessionUser = session.getAttribute("loggedInUser");

        if (!(sessionUser instanceof User)) {

            Map<String, Object> errorResponse = new LinkedHashMap<>();

            errorResponse.put(
                    "error",
                    "Please log in to view notifications."
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse);
        }

        User user = (User) sessionUser;

        if (user.getEmail() == null || user.getEmail().isBlank()) {

            Map<String, Object> errorResponse = new LinkedHashMap<>();

            errorResponse.put(
                    "error",
                    "Customer email is not available."
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse);
        }

        /*
         * Fetch the customer's latest 20 notifications.
         */

        List<OfferNotification> savedNotifications =
                notificationRepository
                        .findTop20ByRecipientEmailIgnoreCaseOrderByIdDesc(
                                user.getEmail()
                        );

        List<Map<String, Object>> notificationList =
                new ArrayList<>();

        for (OfferNotification notification : savedNotifications) {

            String notificationTitle = notification.getTitle();

            String notificationMessage = notification.getMessage();

            String latestCouponCode = null;

            String latestDisplayText = null;

            Long offerId = notification.getOfferId();

            /*
             * IMPORTANT:
             *
             * Do not depend only on the old notification message.
             * Fetch the current offer from the database using offerId.
             *
             * When an admin updates the offer code, the notification
             * will display the current code instead of the old one.
             */

            if (offerId != null) {

                Optional<Offer> optionalOffer =
                        offerRepository.findById(offerId);

                if (optionalOffer.isPresent()) {

                    Offer offer = optionalOffer.get();

                    /*
                     * Always use the latest offer title.
                     */

                    if (offer.getTitle() != null
                            && !offer.getTitle().isBlank()) {

                        notificationTitle = offer.getTitle();
                    }

                    latestCouponCode = offer.getOfferCode();

                    latestDisplayText = offer.getDisplayText();

                    /*
                     * Display the current offer details.
                     * The old saved message is not used when
                     * the offer still exists in the database.
                     */

                    notificationMessage =
                            buildLatestOfferMessage(offer);
                }
            }

            /*
             * Keep the response fields compatible with
             * the existing Dashboard and Offers page JavaScript.
             */

            Map<String, Object> notificationData =
                    new LinkedHashMap<>();

            notificationData.put(
                    "id",
                    notification.getId()
            );

            notificationData.put(
                    "offerId",
                    offerId
            );

            notificationData.put(
                    "title",
                    notificationTitle
            );

            notificationData.put(
                    "message",
                    notificationMessage
            );

            notificationData.put(
                    "read",
                    notification.isRead()
            );

            notificationData.put(
                    "createdAt",
                    notification.getCreatedAt()
            );

            /*
             * Extra current offer fields are available to the frontend.
             */

            notificationData.put(
                    "offerCode",
                    latestCouponCode
            );

            notificationData.put(
                    "displayText",
                    latestDisplayText
            );

            notificationList.add(notificationData);
        }

        /*
         * Get the unread notification count.
         */

        long unreadCount =
                notificationRepository
                        .countByRecipientEmailIgnoreCaseAndReadFalse(
                                user.getEmail()
                        );

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "notifications",
                notificationList
        );

        response.put(
                "unreadCount",
                unreadCount
        );

        return ResponseEntity.ok(response);
    }

    /*
     * BUILD THE MESSAGE USING THE CURRENT OFFER.
     *
     * Examples:
     *
     * Current coupon code: NEWCODE.
     * Offer: 20% OFF.
     *
     * If the admin edits the coupon code, the latest value
     * is used the next time notifications are fetched.
     */

    private String buildLatestOfferMessage(Offer offer) {

        if (!offer.isActive()) {

            return "This offer is currently inactive.";
        }

        String code = offer.getOfferCode();

        String displayText = offer.getDisplayText();

        boolean hasCode =
                code != null && !code.isBlank();

        boolean hasDisplayText =
                displayText != null && !displayText.isBlank();

        if (hasCode && hasDisplayText) {

            return "Current coupon code: "
                    + code.trim()
                    + ". Offer: "
                    + displayText.trim()
                    + ".";
        }

        if (hasCode) {

            return "Current coupon code: "
                    + code.trim()
                    + ".";
        }

        if (hasDisplayText) {

            return "Current offer: "
                    + displayText.trim()
                    + ".";
        }

        if (offer.getDescription() != null
                && !offer.getDescription().isBlank()) {

            return offer.getDescription();
        }

        return "Check the Offers page for the latest offer details.";
    }

    /*
     * MARK A NOTIFICATION AS READ
     */

    @PostMapping("/api/customer-notifications/{id}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(
            @PathVariable("id") Long id,
            HttpSession session) {

        Object sessionUser = session.getAttribute("loggedInUser");

        if (!(sessionUser instanceof User)) {

            Map<String, Object> errorResponse = new LinkedHashMap<>();

            errorResponse.put(
                    "error",
                    "Please log in first."
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse);
        }

        User user = (User) sessionUser;

        if (user.getEmail() == null || user.getEmail().isBlank()) {

            Map<String, Object> errorResponse = new LinkedHashMap<>();

            errorResponse.put(
                    "error",
                    "Customer email is not available."
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(errorResponse);
        }

        /*
         * Only allow the logged-in customer to update
         * their own notification.
         */

        Optional<OfferNotification> optionalNotification =
                notificationRepository
                        .findByIdAndRecipientEmailIgnoreCase(
                                id,
                                user.getEmail()
                        );

        if (optionalNotification.isEmpty()) {

            Map<String, Object> errorResponse = new LinkedHashMap<>();

            errorResponse.put(
                    "error",
                    "Notification not found."
            );

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(errorResponse);
        }

        OfferNotification notification =
                optionalNotification.get();

        notification.setRead(true);

        notificationRepository.save(notification);

        long unreadCount =
                notificationRepository
                        .countByRecipientEmailIgnoreCaseAndReadFalse(
                                user.getEmail()
                        );

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "message",
                "Notification marked as read."
        );

        response.put(
                "unreadCount",
                unreadCount
        );

        return ResponseEntity.ok(response);
    }
}