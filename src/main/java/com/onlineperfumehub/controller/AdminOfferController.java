package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.OfferNotification;
import com.onlineperfumehub.entity.User;

import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.OfferRepository;
import com.onlineperfumehub.repository.UserRepository;

import com.onlineperfumehub.service.OfferEmailService;
import com.onlineperfumehub.service.OfferImageStorageService;

import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;


@Controller
@RequestMapping("/admin/offers")
public class AdminOfferController {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminOfferController.class);

    private static final Set<String> ALLOWED_TARGET_URLS = Set.of(
            "/perfumes",
            "/gifting-collection",
            "/budget-gifts",
            "/custom-hamper",
            "/dashboard"
    );

    private final OfferRepository offerRepository;

    private final UserRepository userRepository;

    private final OfferNotificationRepository offerNotificationRepository;

    private final OfferImageStorageService offerImageStorageService;

    private final OfferEmailService offerEmailService;


    public AdminOfferController(
            OfferRepository offerRepository,
            UserRepository userRepository,
            OfferNotificationRepository offerNotificationRepository,
            OfferImageStorageService offerImageStorageService,
            OfferEmailService offerEmailService) {

        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
        this.offerNotificationRepository = offerNotificationRepository;
        this.offerImageStorageService = offerImageStorageService;
        this.offerEmailService = offerEmailService;
    }


    // ==========================================
    // ADMIN SESSION CHECK
    // ==========================================

    private boolean isAdmin(HttpSession session) {

        Object loggedInObject =
                session.getAttribute("loggedInUser");

        if (!(loggedInObject instanceof User)) {
            return false;
        }

        User user = (User) loggedInObject;

        String role = user.getRole();

        return role != null
                && (
                    role.equalsIgnoreCase("ADMIN")
                    || role.equalsIgnoreCase("ROLE_ADMIN")
                );
    }


    // ==========================================
    // SHOW ALL OFFERS
    // URL: /admin/offers
    // ==========================================

    @GetMapping
    public String showOffers(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please login as admin to manage offers."
            );

            return "redirect:/login";
        }

        List<Offer> offers = offerRepository.findAll();

        model.addAttribute("offers", offers);

        return "admin/offers";
    }


    // ==========================================
    // SHOW NEW OFFER FORM
    // URL: /admin/offers/new
    // ==========================================

    @GetMapping("/new")
    public String showNewOfferForm(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Admin login required."
            );

            return "redirect:/login";
        }

        model.addAttribute("offer", new Offer());

        model.addAttribute("pageTitle", "Create New Offer");

        return "admin/offer-form";
    }


    // ==========================================
    // EDIT EXISTING OFFER
    // URL: /admin/offers/{id}/edit
    // ==========================================

    @GetMapping("/{id}/edit")
    public String editOffer(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Admin login required."
            );

            return "redirect:/login";
        }

        Optional<Offer> optionalOffer =
                offerRepository.findById(id);

        if (optionalOffer.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Offer not found."
            );

            return "redirect:/admin/offers";
        }

        model.addAttribute(
                "offer",
                optionalOffer.get()
        );

        model.addAttribute(
                "pageTitle",
                "Edit Offer"
        );

        return "admin/offer-form";
    }


    // ==========================================
    // SAVE OFFER
    // URL: POST /admin/offers/save
    // ==========================================

    @PostMapping("/save")
    public String saveOffer(
            @ModelAttribute("offer") Offer offer,
            @RequestParam(
                    value = "image",
                    required = false
            ) MultipartFile image,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Admin login required."
            );

            return "redirect:/login";
        }

        boolean editing = offer.getId() != null;

        Offer existingOffer = null;

        boolean wasActive = false;

        // ======================================
        // LOAD EXISTING OFFER
        // ======================================

        if (editing) {

            Optional<Offer> existingOptional =
                    offerRepository.findById(offer.getId());

            if (existingOptional.isEmpty()) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Offer not found."
                );

                return "redirect:/admin/offers";
            }

            existingOffer = existingOptional.get();

            wasActive = existingOffer.isActive();

            // Existing image ko preserve karo.
            offer.setImagePath(
                    existingOffer.getImagePath()
            );

            offer.setCreatedAt(
                    existingOffer.getCreatedAt()
            );
        }


        // ======================================
        // VALIDATE TITLE
        // ======================================

        if (offer.getTitle() == null
                || offer.getTitle().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter the offer title."
            );

            return editing
                    ? "redirect:/admin/offers/"
                        + offer.getId() + "/edit"
                    : "redirect:/admin/offers/new";
        }


        // ======================================
        // VALIDATE TARGET URL
        // ======================================

        String targetUrl = offer.getTargetUrl();

        if (targetUrl == null || targetUrl.isBlank()) {

            targetUrl = "/perfumes";

        } else {

            targetUrl = targetUrl.trim();
        }

        if (!ALLOWED_TARGET_URLS.contains(targetUrl)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a valid offer destination."
            );

            return editing
                    ? "redirect:/admin/offers/"
                        + offer.getId() + "/edit"
                    : "redirect:/admin/offers/new";
        }

        offer.setTargetUrl(targetUrl);


        // ======================================
        // VALIDATE OFFER CODE
        // ======================================

        if (offer.getOfferCode() != null) {

            offer.setOfferCode(
                    offer.getOfferCode().trim()
            );
        }


        // ======================================
        // SAVE UPLOADED IMAGE
        // ======================================

        if (image != null && !image.isEmpty()) {

            try {

                String imagePath =
                        offerImageStorageService.store(image);

                offer.setImagePath(imagePath);

            } catch (Exception imageException) {

                logger.error(
                        "Offer image upload failed.",
                        imageException
                );

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Offer image upload failed. Please try again."
                );

                return editing
                        ? "redirect:/admin/offers/"
                            + offer.getId() + "/edit"
                        : "redirect:/admin/offers/new";
            }
        }


        // ======================================
        // PRESERVE IMAGE IF NO NEW IMAGE UPLOADED
        // ======================================

        if (editing
                && (offer.getImagePath() == null
                || offer.getImagePath().isBlank())) {

            offer.setImagePath(
                    existingOffer.getImagePath()
            );
        }


        // ======================================
        // SAVE OFFER TO DATABASE
        // ======================================

        Offer savedOffer;

        try {

            savedOffer =
                    offerRepository.saveAndFlush(offer);

        } catch (Exception saveException) {

            logger.error(
                    "Could not save offer.",
                    saveException
            );

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Offer could not be saved. Please check the entered details."
            );

            return editing
                    ? "redirect:/admin/offers/"
                        + offer.getId() + "/edit"
                    : "redirect:/admin/offers/new";
        }


        // ======================================
        // SEND NOTIFICATIONS ONLY WHEN REQUIRED
        // ======================================

        boolean shouldNotify =
                savedOffer.isActive()
                && (!editing || !wasActive);

        int notifiedCustomers = 0;

        boolean notificationFailed = false;

        OfferEmailService.EmailSendResult emailResult = null;

        boolean emailSendingFailed = false;


        if (shouldNotify) {

            // ----------------------------------
            // IN-APP NOTIFICATIONS
            // ----------------------------------

            try {

                notifiedCustomers =
                        notifyCustomers(savedOffer);

            } catch (Exception notificationException) {

                notificationFailed = true;

                logger.error(
                        "In-app offer notification failed.",
                        notificationException
                );
            }


            // ----------------------------------
            // EMAIL NOTIFICATIONS
            // ----------------------------------

            try {

                emailResult =
                        offerEmailService
                                .sendOfferToAllCustomers(savedOffer);

            } catch (Exception emailException) {

                emailSendingFailed = true;

                logger.error(
                        "Offer email notification process failed.",
                        emailException
                );
            }
        }


        // ======================================
        // SUCCESS MESSAGE
        // ======================================

        if (editing) {

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Offer updated successfully."
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Offer created successfully."
            );
        }


        // ======================================
        // NOTIFICATION RESULT MESSAGE
        // ======================================

        if (shouldNotify) {

            if (notificationFailed) {

                redirectAttributes.addFlashAttribute(
                        "warningMessage",
                        "Offer saved, but in-app notifications could not be completed."
                );

            } else {

                redirectAttributes.addFlashAttribute(
                        "notificationMessage",
                        "In-app notifications created for "
                                + notifiedCustomers
                                + " customers."
                );
            }


            // ----------------------------------
            // EMAIL RESULT MESSAGE
            // ----------------------------------

            if (emailSendingFailed) {

                redirectAttributes.addFlashAttribute(
                        "emailWarningMessage",
                        "Offer saved, but the email sending process failed. Check the application console."
                );

            } else if (emailResult != null) {

                String emailMessage =
                        "Offer emails sent: "
                        + emailResult.getSentCount()
                        + " out of "
                        + emailResult.getRecipientCount()
                        + " verified customer email addresses.";

                if (emailResult.getFailedCount() > 0) {

                    emailMessage +=
                            " Failed emails: "
                            + emailResult.getFailedCount()
                            + ". Check the application console.";
                }

                redirectAttributes.addFlashAttribute(
                        "emailMessage",
                        emailMessage
                );
            }

        } else {

            redirectAttributes.addFlashAttribute(
                    "notificationMessage",
                    "No new notifications sent because the offer was not newly activated."
            );
        }


        return "redirect:/admin/offers";
    }


    // ==========================================
    // DELETE OFFER
    // URL: POST /admin/offers/{id}/delete
    // ==========================================

    @PostMapping("/{id}/delete")
    public String deleteOffer(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Admin login required."
            );

            return "redirect:/login";
        }

        Optional<Offer> optionalOffer =
                offerRepository.findById(id);

        if (optionalOffer.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Offer not found."
            );

            return "redirect:/admin/offers";
        }

        Offer offer = optionalOffer.get();

        String imagePath = offer.getImagePath();

        try {

            offerRepository.delete(offer);

            if (imagePath != null
                    && !imagePath.isBlank()) {

                try {

                    offerImageStorageService.delete(imagePath);

                } catch (Exception imageDeleteException) {

                    logger.warn(
                            "Offer deleted, but its image could not be deleted: {}",
                            imagePath,
                            imageDeleteException
                    );
                }
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Offer deleted successfully."
            );

        } catch (Exception deleteException) {

            logger.error(
                    "Could not delete offer with ID {}",
                    id,
                    deleteException
            );

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Offer could not be deleted."
            );
        }

        return "redirect:/admin/offers";
    }


    // ==========================================
    // CREATE IN-APP NOTIFICATIONS
    // ==========================================

    private int notifyCustomers(Offer offer) {

        if (offer == null || !offer.isActive()) {
            return 0;
        }

        List<User> users = userRepository.findAll();

        List<OfferNotification> notifications =
                new ArrayList<>();

        String title = offer.getTitle();

        if (title == null || title.isBlank()) {
            title = "Special Offer";
        }

        if (title.length() > 150) {
            title = title.substring(0, 150);
        }


        StringBuilder messageBuilder = new StringBuilder();

        messageBuilder.append(
                "A new offer is available: "
        );

        messageBuilder.append(title);


        if (offer.getDisplayText() != null
                && !offer.getDisplayText().isBlank()) {

            messageBuilder.append(" - ");

            messageBuilder.append(
                    offer.getDisplayText().trim()
            );
        }


        if (offer.getOfferCode() != null
                && !offer.getOfferCode().isBlank()) {

            messageBuilder.append(". Use code: ");

            messageBuilder.append(
                    offer.getOfferCode().trim()
            );
        }


        String message = messageBuilder.toString();

        if (message.length() > 500) {
            message = message.substring(0, 500);
        }


        for (User user : users) {

            if (user == null) {
                continue;
            }

            String role = user.getRole();

            if (role != null) {

                String normalizedRole =
                        role.trim().toUpperCase(Locale.ROOT);

                if (normalizedRole.equals("ADMIN")
                        || normalizedRole.equals("ROLE_ADMIN")) {

                    continue;
                }
            }


            String email = user.getEmail();

            if (email == null || email.isBlank()) {
                continue;
            }


            OfferNotification notification =
                    new OfferNotification();

            notification.setRecipientEmail(email.trim());

            notification.setOfferId(offer.getId());

            notification.setTitle(title);

            notification.setMessage(message);

            notification.setRead(false);

            notifications.add(notification);
        }


        if (!notifications.isEmpty()) {

            offerNotificationRepository.saveAll(
                    notifications
            );
        }

        return notifications.size();
    }
}