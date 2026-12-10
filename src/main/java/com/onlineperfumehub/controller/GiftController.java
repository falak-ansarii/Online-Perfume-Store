package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.ContactMessage;
import com.onlineperfumehub.entity.CustomHamperRequest;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.ContactMessageRepository;
import com.onlineperfumehub.repository.CustomHamperRequestRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GiftController {
    private final CustomHamperRequestRepository hamperRepository;
    private final ContactMessageRepository contactRepository;

    public GiftController(CustomHamperRequestRepository hamperRepository, ContactMessageRepository contactRepository) {
        this.hamperRepository = hamperRepository;
        this.contactRepository = contactRepository;
    }

    private void addGuestData(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) { model.addAttribute("user", user); model.addAttribute("loggedIn", true); }
        else { model.addAttribute("loggedIn", false); }
    }

    @GetMapping("/mood-finder") public String moodFinder(Model model, HttpSession session) { addGuestData(model, session); return "customer/mood-finder"; }
    @GetMapping("/budget-gifts") public String budgetGifts(Model model, HttpSession session) { addGuestData(model, session); return "customer/budget-gifts"; }
    @GetMapping("/gifting-collection") public String giftingCollection(Model model, HttpSession session) { addGuestData(model, session); return "customer/gifting-collection"; }

    @GetMapping("/custom-hamper")
    public String customHamper(Model model, HttpSession session, @RequestParam(name="submitted", required=false) String submitted) {
        addGuestData(model, session);
        if (submitted != null) model.addAttribute("successMessage", "Your custom hamper request has been submitted. You can check updates in your notification bell.");
        return "customer/custom-hamper";
    }

    @PostMapping("/custom-hamper")
    public String submitCustomHamper(@RequestParam String name, @RequestParam String email, @RequestParam String phone,
            HttpSession session,
            @RequestParam String budget, @RequestParam String occasion,
            @RequestParam(name="mood", required=false, defaultValue="") String mood,
            @RequestParam(name="perfume", required=false, defaultValue="") String perfume,
            @RequestParam(name="chocolate", required=false, defaultValue="") String chocolate,
            @RequestParam(name="flowers", required=false, defaultValue="") String flowers,
            @RequestParam(name="extraGift", required=false, defaultValue="") String extraGift,
            @RequestParam(name="message", required=false, defaultValue="") String message) {
        CustomHamperRequest request = new CustomHamperRequest();
        request.setName(name.trim()); request.setEmail(email.trim()); request.setPhone(phone.trim());
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        request.setNotificationEmail(loggedInUser != null && loggedInUser.getEmail() != null
                ? loggedInUser.getEmail() : email.trim());
        request.setBudget(budget); request.setOccasion(occasion); request.setMood(mood); request.setPerfume(perfume);
        request.setChocolate(chocolate); request.setFlowers(flowers); request.setExtraGift(extraGift); request.setMessage(message);
        hamperRepository.save(request);
        return "redirect:/custom-hamper?submitted=1";
    }

    @GetMapping("/offers") public String offers(Model model, HttpSession session) { addGuestData(model, session); return "customer/offers"; }
    @GetMapping("/contact")
    public String contact(Model model, HttpSession session, @RequestParam(name="submitted", required=false) String submitted) {
        addGuestData(model, session);
        if (submitted != null) model.addAttribute("successMessage", "Thank you! Your message has been sent to our team.");
        return "customer/contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name, @RequestParam String email,
            @RequestParam String subject, @RequestParam String message) {
        ContactMessage contact = new ContactMessage();
        contact.setName(name.trim()); contact.setEmail(email.trim()); contact.setSubject(subject.trim()); contact.setMessage(message.trim());
        contactRepository.save(contact);
        return "redirect:/contact?submitted=1";
    }
}
