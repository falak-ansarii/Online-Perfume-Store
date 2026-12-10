package com.onlineperfumehub.service;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.UserRepository;

import jakarta.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OfferEmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(OfferEmailService.class);

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    @Value("${app.base-url:http://localhost:8082}")
    private String appBaseUrl;


    public OfferEmailService(
            JavaMailSender mailSender,
            UserRepository userRepository) {

        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }


    public EmailSendResult sendOfferToAllCustomers(Offer offer) {

        if (offer == null) {
            throw new IllegalArgumentException(
                    "Offer cannot be null.");
        }

        if (!offer.isActive()) {
            logger.info(
                    "Offer is inactive. Email sending skipped.");

            return new EmailSendResult(0, 0, 0);
        }

        if (senderEmail == null || senderEmail.isBlank()) {
            throw new IllegalStateException(
                    "Gmail sender email is not configured.");
        }

        List<User> users = userRepository.findAll();

        Set<String> processedEmails = new HashSet<>();

        int recipientCount = 0;
        int sentCount = 0;
        int failedCount = 0;

        for (User user : users) {

            if (user == null) {
                continue;
            }

            /*
             * Admin accounts ko skip karo.
             */
            String role = user.getRole();

            if (role != null) {

                String normalizedRole =
                        role.trim().toUpperCase(Locale.ROOT);

                if (normalizedRole.equals("ADMIN")
                        || normalizedRole.equals("ROLE_ADMIN")) {

                    continue;
                }
            }

            /*
             * Sirf verified customers ko email jayega.
             */
            if (!user.isEmailVerified()) {
                continue;
            }

            String email = user.getEmail();

            if (email == null || email.isBlank()) {
                continue;
            }

            email = email.trim();

            /*
             * Duplicate email par multiple emails nahi jayenge.
             */
            String normalizedEmail =
                    email.toLowerCase(Locale.ROOT);

            if (!processedEmails.add(normalizedEmail)) {
                continue;
            }

            recipientCount++;

            try {

                sendSingleOfferEmail(email, offer);

                sentCount++;

            } catch (Exception exception) {

                failedCount++;

                logger.error(
                        "Offer email could not be sent to {}",
                        email,
                        exception);
            }
        }

        logger.info(
                "Offer email result: eligible={}, sent={}, failed={}",
                recipientCount,
                sentCount,
                failedCount);

        return new EmailSendResult(
                recipientCount,
                sentCount,
                failedCount);
    }


    private void sendSingleOfferEmail(
            String recipientEmail,
            Offer offer) throws Exception {

        MimeMessage message =
                mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(
                        message,
                        true,
                        StandardCharsets.UTF_8.name());

        helper.setFrom(senderEmail);
        helper.setTo(recipientEmail);

        String title = safeText(offer.getTitle());

        if (title.isBlank()) {
            title = "Special Offer";
        }

        helper.setSubject(
                "Special Offer - " + title);

        String description =
                safeText(offer.getDescription());

        String displayText =
                safeText(offer.getDisplayText());

        String offerCode =
                safeText(offer.getOfferCode());

        String imageUrl =
                buildAbsoluteUrl(offer.getImagePath());

        String targetUrl =
                buildAbsoluteUrl(offer.getTargetUrl());

        StringBuilder html = new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">
                </head>

                <body style="
                    margin:0;
                    padding:0;
                    background-color:#f7f0e9;
                    font-family:Arial,Helvetica,sans-serif;
                    color:#351b20;
                ">

                <div style="
                    max-width:620px;
                    margin:25px auto;
                    background-color:#ffffff;
                    border-radius:14px;
                    overflow:hidden;
                    border:1px solid #eadbd1;
                ">

                <div style="
                    background-color:#351b20;
                    padding:28px 20px;
                    text-align:center;
                ">

                <h1 style="
                    margin:0;
                    color:#e8c98e;
                    font-family:Georgia,serif;
                    font-size:27px;
                    letter-spacing:1px;
                ">
                    Perfume &amp; Gifting Hub
                </h1>

                <p style="
                    margin:10px 0 0;
                    color:#ffffff;
                    font-size:13px;
                ">
                    A little luxury, just for you
                </p>

                </div>

                <div style="padding:25px 22px;">

                <p style="
                    font-size:15px;
                    line-height:1.7;
                    margin-top:0;
                ">
                    Hello,
                </p>

                <p style="
                    font-size:15px;
                    line-height:1.7;
                ">
                    We have a special offer waiting for you.
                    Explore our latest perfumes and gifting
                    collection and make your moments memorable.
                </p>
                """);

        if (!imageUrl.isBlank()) {

            html.append("""
                    <div style="text-align:center;margin:25px 0;">

                    <img src="
                    """);

            html.append(escapeHtml(imageUrl));

            html.append("""
                    "
                    alt="Special Offer"
                    style="
                        display:block;
                        max-width:100%;
                        width:100%;
                        max-height:320px;
                        object-fit:cover;
                        border-radius:10px;
                        margin:0 auto;
                    ">

                    </div>
                    """);
        }

        html.append("""
                <div style="
                    background-color:#fbf6ef;
                    border:1px solid #ead8c3;
                    border-radius:10px;
                    padding:22px;
                    text-align:center;
                ">

                <h2 style="
                    margin:0 0 15px;
                    color:#6c2938;
                    font-family:Georgia,serif;
                    font-size:25px;
                ">
                """);

        html.append(escapeHtml(title));

        html.append("""
                </h2>
                """);

        if (!displayText.isBlank()) {

            html.append("""
                    <p style="
                        font-size:18px;
                        font-weight:bold;
                        color:#9a6b32;
                        line-height:1.6;
                    ">
                    """);

            html.append(escapeHtml(displayText));

            html.append("""
                    </p>
                    """);
        }

        if (!description.isBlank()) {

            html.append("""
                    <p style="
                        font-size:14px;
                        line-height:1.8;
                        color:#59464a;
                    ">
                    """);

            html.append(escapeHtml(description));

            html.append("""
                    </p>
                    """);
        }

        if (!offerCode.isBlank()) {

            html.append("""
                    <div style="
                        margin:20px 0;
                        padding:15px;
                        border:1px dashed #b38b55;
                        border-radius:8px;
                    ">

                    <p style="
                        margin:0 0 8px;
                        font-size:12px;
                        color:#725a4b;
                    ">
                        YOUR OFFER CODE
                    </p>

                    <strong style="
                        color:#6c2938;
                        font-size:22px;
                        letter-spacing:2px;
                    ">
                    """);

            html.append(escapeHtml(offerCode));

            html.append("""
                    </strong>
                    </div>
                    """);
        }

        html.append("""
                <div style="margin-top:25px;">

                <a href="
                """);

        html.append(escapeHtml(targetUrl));

        html.append("""
                "
                style="
                    display:inline-block;
                    padding:14px 28px;
                    background-color:#6c2938;
                    color:#ffffff;
                    text-decoration:none;
                    border-radius:6px;
                    font-weight:bold;
                    font-size:14px;
                ">
                    VIEW OFFER
                </a>

                </div>

                </div>

                <p style="
                    text-align:center;
                    font-size:13px;
                    color:#78666a;
                    line-height:1.7;
                    padding:0 15px;
                ">
                    Thank you for being part of Perfume &amp;
                    Gifting Hub.
                </p>

                </div>

                <div style="
                    background-color:#351b20;
                    padding:18px;
                    text-align:center;
                    color:#e8c98e;
                    font-size:12px;
                ">
                    Perfume &amp; Gifting Hub
                </div>

                </div>

                </body>
                </html>
                """);

        String plainText =
                "Special Offer: " + title
                + "\n\n" + description
                + "\n\n" + displayText
                + (offerCode.isBlank()
                    ? ""
                    : "\n\nOffer Code: " + offerCode)
                + "\n\nView Offer: " + targetUrl;

        helper.setText(
                plainText,
                html.toString());

        mailSender.send(message);
    }


    private String buildAbsoluteUrl(String path) {

        if (path == null || path.isBlank()) {
            return "";
        }

        String trimmedPath = path.trim();

        if (trimmedPath.startsWith("https://")
                || trimmedPath.startsWith("http://")) {

            return trimmedPath;
        }

        String baseUrl = appBaseUrl;

        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:8082";
        }

        while (baseUrl.endsWith("/")) {
            baseUrl =
                    baseUrl.substring(0, baseUrl.length() - 1);
        }

        if (!trimmedPath.startsWith("/")) {
            trimmedPath = "/" + trimmedPath;
        }

        return baseUrl + trimmedPath;
    }


    private String safeText(String value) {

        return value == null ? "" : value.trim();
    }


    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }


    public static class EmailSendResult {

        private final int recipientCount;
        private final int sentCount;
        private final int failedCount;


        public EmailSendResult(
                int recipientCount,
                int sentCount,
                int failedCount) {

            this.recipientCount = recipientCount;
            this.sentCount = sentCount;
            this.failedCount = failedCount;
        }


        public int getRecipientCount() {
            return recipientCount;
        }


        public int getSentCount() {
            return sentCount;
        }


        public int getFailedCount() {
            return failedCount;
        }
    }
}