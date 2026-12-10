package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.entity.Perfume;
import com.onlineperfumehub.repository.PerfumeRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class PerfumeController {

    private final PerfumeRepository perfumeRepository;

    public PerfumeController(PerfumeRepository perfumeRepository) {
        this.perfumeRepository = perfumeRepository;
    }

    // =====================================================
    // HELPER METHOD
    // ADD USER INFORMATION IF LOGGED IN
    // =====================================================

    private void addUserDetails(Model model, HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {

            User user = (User) loggedInUser;

            model.addAttribute("user", user);
            model.addAttribute("loggedIn", true);

        } else {

            model.addAttribute("loggedIn", false);

        }
    }

    // =====================================================
    // PERFUMES PAGE
    // PUBLIC PAGE - LOGIN NOT REQUIRED
    // =====================================================

    @GetMapping("/perfumes")
    public String perfumes(
            Model model,
            HttpSession session) {

        addUserDetails(model, session);

        return "customer/perfumes";
    }

    // =====================================================
    // CUSTOMER PERFUME API
    // PUBLIC API
    // =====================================================

    @GetMapping("/api/customer-perfumes")
    @ResponseBody
    public List<Perfume> getCustomerPerfumes() {

        return perfumeRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    // =====================================================
    // PRODUCT DETAILS PAGE
    // PUBLIC PAGE - LOGIN NOT REQUIRED
    // =====================================================

    @GetMapping("/product-details")
    public String productDetails(
            Model model,
            HttpSession session) {

        addUserDetails(model, session);

        return "customer/product-details";
    }

    // =====================================================
    // CART PAGE
    // LOGIN REQUIRED
    // =====================================================

    @GetMapping("/cart")
    public String cart(
            Model model,
            HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {

            return "redirect:/login?returnTo=/cart";

        }

        User user = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            return "redirect:/admin";

        }

        model.addAttribute("user", user);
        model.addAttribute("loggedIn", true);

        return "customer/cart";
    }

    // =====================================================
    // WISHLIST PAGE
    // LOGIN REQUIRED
    // =====================================================

    @GetMapping("/wishlist")
    public String wishlist(
            Model model,
            HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {

            return "redirect:/login?returnTo=/wishlist";

        }

        User user = (User) loggedInUser;

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            return "redirect:/admin";

        }

        model.addAttribute("user", user);
        model.addAttribute("loggedIn", true);

        return "customer/wishlist";
    }

}