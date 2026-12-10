package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.ContactMessage;
import com.onlineperfumehub.entity.CustomHamperRequest;
import com.onlineperfumehub.entity.OfferNotification;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.ContactMessageRepository;
import com.onlineperfumehub.repository.CustomHamperRequestRepository;
import com.onlineperfumehub.repository.OfferNotificationRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminCustomerRequestsController {
    private final CustomHamperRequestRepository hamperRepository;
    private final ContactMessageRepository contactRepository;
    private final OfferNotificationRepository notificationRepository;

    public AdminCustomerRequestsController(CustomHamperRequestRepository hamperRepository, ContactMessageRepository contactRepository,
            OfferNotificationRepository notificationRepository) {
        this.hamperRepository = hamperRepository; this.contactRepository = contactRepository; this.notificationRepository = notificationRepository;
    }

    private boolean isAdmin(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        return value instanceof User && "ADMIN".equalsIgnoreCase(((User) value).getRole());
    }
    private String guard(HttpSession session) { return isAdmin(session) ? null : "redirect:/login"; }

    @GetMapping("/admin/customer-requests")
    public String hamperRequests(HttpSession session, Model model) {
        String redirect = guard(session); if (redirect != null) return redirect;
        model.addAttribute("requests", hamperRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        return "admin/customer-requests";
    }

    @PostMapping("/admin/customer-requests/{id}/status")
    public String updateHamperStatus(@PathVariable Long id, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        String redirect = guard(session); if (redirect != null) return redirect;
        CustomHamperRequest request = hamperRepository.findById(id).orElse(null);
        String clean = status == null ? "" : status.trim().toUpperCase();
        if (request != null && (clean.equals("APPROVED") || clean.equals("REJECTED") || clean.equals("IN_REVIEW"))) {
            request.setStatus(clean); hamperRepository.save(request);
            OfferNotification notification = new OfferNotification();
            notification.setRecipientEmail(request.getNotificationEmail() != null && !request.getNotificationEmail().isBlank()
                    ? request.getNotificationEmail() : request.getEmail()); notification.setOfferId(null);
            notification.setTitle("Custom Hamper Request Update");
            String message = clean.equals("APPROVED")
                    ? "Good news! Your custom hamper request #" + request.getId() + " has been approved. Our team will contact you soon."
                    : clean.equals("REJECTED")
                    ? "Your custom hamper request #" + request.getId() + " could not be approved. Please contact us if you need help."
                    : "Your custom hamper request #" + request.getId() + " is under review. We will update you soon.";
            notification.setMessage(message); notificationRepository.save(notification);
            redirectAttributes.addFlashAttribute("successMessage", "Request status updated and customer notification saved.");
        }
        return "redirect:/admin/customer-requests";
    }

    @GetMapping("/admin/contact-messages")
    public String contactMessages(HttpSession session, Model model) {
        String redirect = guard(session); if (redirect != null) return redirect;
        model.addAttribute("messages", contactRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        return "admin/contact-messages";
    }

    @PostMapping("/admin/contact-messages/{id}/status")
    public String updateContactStatus(@PathVariable Long id, @RequestParam String status, HttpSession session, RedirectAttributes redirectAttributes) {
        String redirect = guard(session); if (redirect != null) return redirect;
        ContactMessage message = contactRepository.findById(id).orElse(null);
        String clean = status == null ? "" : status.trim().toUpperCase();
        if (message != null && (clean.equals("NEW") || clean.equals("IN_PROGRESS") || clean.equals("RESOLVED"))) {
            message.setStatus(clean); contactRepository.save(message);
            redirectAttributes.addFlashAttribute("successMessage", "Contact message status updated.");
        }
        return "redirect:/admin/contact-messages";
    }
}
