package com.onlineperfumehub.service;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.UserRepository;

import jakarta.mail.internet.InternetAddress;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.base-url:http://localhost:8082}")
    private String baseUrl;

    public EmailService(
            JavaMailSender mailSender,
            UserRepository userRepository) {

        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }

    // =====================================================
    // GENERATE SIX-DIGIT OTP
    // =====================================================

    public String generateOtp() {

        return String.valueOf(
                100000 + secureRandom.nextInt(900000)
        );
    }

    // =====================================================
    // SEND VERIFICATION OTP
    // =====================================================

    public void sendVerificationCode(
            String recipientEmail,
            String customerName,
            String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);

        message.setSubject(
                "Verify Your Email - Perfume & Gifting Hub"
        );

        message.setText(
                "Hello " + customerName + ",\n\n"
                + "Thank you for registering with Perfume & Gifting Hub!\n\n"
                + "Your email verification OTP is: " + otp + "\n\n"
                + "This OTP is valid for 5 minutes.\n\n"
                + "Enter this code on the verification page "
                + "to complete your registration.\n\n"
                + "If you did not request this registration, "
                + "you can ignore this email.\n\n"
                + "Regards,\n"
                + "Perfume & Gifting Hub"
        );

        mailSender.send(message);
    }

    // =====================================================
    // SEND OFFERS TO VERIFIED CUSTOMERS ONLY
    // =====================================================

    public OfferEmailResult sendOfferToRegisteredCustomers(
            Offer offer,
            List<User> registeredUsers) {

        int attempted = 0;
        int acceptedBySmtp = 0;
        int failed = 0;
        int skipped = 0;

        for (User suppliedUser : registeredUsers) {

            if (suppliedUser == null
                    || suppliedUser.getEmail() == null
                    || suppliedUser.getEmail().isBlank()) {

                skipped++;
                continue;
            }

            if (suppliedUser.getRole() != null
                    && suppliedUser.getRole().equalsIgnoreCase("ADMIN")) {

                skipped++;
                continue;
            }

            String normalizedEmail = suppliedUser.getEmail()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            User databaseUser = userRepository
                    .findByEmail(normalizedEmail)
                    .orElse(null);

            if (databaseUser == null
                    || !databaseUser.isEmailVerified()) {

                skipped++;
                continue;
            }

            try {

                InternetAddress address =
                        new InternetAddress(databaseUser.getEmail());

                address.validate();

            } catch (Exception exception) {

                failed++;
                continue;
            }

            attempted++;

            try {

                sendOfferEmail(databaseUser.getEmail(), offer);

                acceptedBySmtp++;

            } catch (MailException exception) {

                failed++;

                System.err.println(
                        "Offer email failed for: "
                        + databaseUser.getEmail()
                );

                exception.printStackTrace();
            }
        }

        return new OfferEmailResult(
                attempted,
                acceptedBySmtp,
                failed,
                skipped
        );
    }

    // =====================================================
    // SEND ONE OFFER EMAIL
    // =====================================================

    private void sendOfferEmail(
            String recipientEmail,
            Offer offer) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);

        String offerTitle = offer.getTitle() == null
                ? "Special Offer"
                : offer.getTitle();

        String displayText = offer.getDisplayText() == null
                ? ""
                : offer.getDisplayText().trim();

        String description = offer.getDescription() == null
                ? ""
                : offer.getDescription().trim();

        String couponCode =
                offer.getOfferCode() == null
                || offer.getOfferCode().isBlank()
                ? "No coupon code required"
                : offer.getOfferCode().trim();

        String targetUrl =
                offer.getTargetUrl() == null
                || offer.getTargetUrl().isBlank()
                ? "/offers"
                : offer.getTargetUrl().trim();

        String cleanBaseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;

        String cleanTargetUrl = targetUrl.startsWith("/")
                ? targetUrl
                : "/" + targetUrl;

        String offerLink = cleanBaseUrl + cleanTargetUrl;

        message.setSubject(
                "Special Offer: "
                + offerTitle
                + " | Perfume & Gifting Hub"
        );

        message.setText(
                "Hello Customer,\n\n"
                + "We have a special offer for you!\n\n"
                + "OFFER: " + offerTitle + "\n\n"
                + "OFFER DETAILS:\n"
                + description + "\n\n"
                + "DISCOUNT:\n"
                + displayText + "\n\n"
                + "COUPON CODE:\n"
                + couponCode + "\n\n"
                + "Visit our website to explore the offer:\n"
                + offerLink + "\n\n"
                + "Thank you for choosing Perfume & Gifting Hub!\n\n"
                + "Regards,\n"
                + "Perfume & Gifting Hub"
        );

        mailSender.send(message);
    }

    // =====================================================
    // OFFER EMAIL RESULT
    // =====================================================

    public static class OfferEmailResult {

        private final int attempted;
        private final int acceptedBySmtp;
        private final int failed;
        private final int skipped;

        public OfferEmailResult(
                int attempted,
                int acceptedBySmtp,
                int failed,
                int skipped) {

            this.attempted = attempted;
            this.acceptedBySmtp = acceptedBySmtp;
            this.failed = failed;
            this.skipped = skipped;
        }

        public int getAttempted() {
            return attempted;
        }

        public int getAcceptedBySmtp() {
            return acceptedBySmtp;
        }

        public int getFailed() {
            return failed;
        }

        public int getSkipped() {
            return skipped;
        }
    }
}