package com.onlineperfumehub.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AllergyPreferencesController {

    @GetMapping("/allergy-preferences")
    public String showAllergyPreferences(HttpSession session, Model model) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login?returnTo=/allergy-preferences";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("loggedIn", true);

        return "customer/allergy-preferences";
    }
}