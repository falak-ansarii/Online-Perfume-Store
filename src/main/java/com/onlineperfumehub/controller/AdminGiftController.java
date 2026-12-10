package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.GiftProduct;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.GiftProductRepository;
import com.onlineperfumehub.service.GiftImageStorageService;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Controller
public class AdminGiftController {

    private static final List<String> CATEGORIES = List.of(
            "jewellery",
            "chocolates",
            "wallets",
            "watches",
            "bouquets",
            "teddies",
            "giftsets",
            "keepsakes"
    );

    private final GiftProductRepository giftRepository;
    private final GiftImageStorageService imageStorageService;

    public AdminGiftController(
            GiftProductRepository giftRepository,
            GiftImageStorageService imageStorageService) {

        this.giftRepository = giftRepository;
        this.imageStorageService = imageStorageService;
    }

    // ADMIN LOGIN CHECK

    private boolean isAdmin(HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return false;
        }

        User user = (User) loggedInUser;

        return user.getRole() != null
                && (user.getRole().equalsIgnoreCase("ADMIN")
                || user.getRole().equalsIgnoreCase("ROLE_ADMIN"));
    }

    private String adminName(HttpSession session) {

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {

            User user = (User) loggedInUser;

            if (user.getFullName() != null) {
                return user.getFullName();
            }
        }

        return "Admin";
    }

    // FORM ATTRIBUTES

    private void addFormAttributes(
            Model model,
            HttpSession session,
            GiftProduct gift,
            boolean isEdit) {

        model.addAttribute("gift", gift);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("adminName", adminName(session));
    }

    private String showFormError(
            Model model,
            HttpSession session,
            GiftProduct gift,
            boolean isEdit,
            String message) {

        addFormAttributes(model, session, gift, isEdit);

        model.addAttribute("error", message);

        return "admin/gift-form";
    }

    // SEARCH AND VIEW ALL GIFTS

    @GetMapping("/admin/gifts")
    public String showGifts(
            @RequestParam(
                    name = "q",
                    required = false,
                    defaultValue = ""
            ) String query,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        String searchText = query.trim();

        List<GiftProduct> allGifts =
                giftRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "id")
                );

        List<GiftProduct> filteredGifts =
                allGifts.stream()
                        .filter(gift ->
                                searchText.isBlank()
                                || containsIgnoreCase(
                                        gift.getName(), searchText)
                                || containsIgnoreCase(
                                        gift.getCategory(), searchText)
                                || containsIgnoreCase(
                                        gift.getDescription(), searchText)
                        )
                        .toList();

        model.addAttribute("gifts", filteredGifts);
        model.addAttribute("q", searchText);
        model.addAttribute("totalGifts", allGifts.size());
        model.addAttribute("adminName", adminName(session));

        return "admin/gifts";
    }

    private boolean containsIgnoreCase(
            String value,
            String query) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(query.toLowerCase(Locale.ROOT));
    }

    // OPEN ADD GIFT FORM

    @GetMapping("/admin/gifts/new")
    public String showCreateForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        GiftProduct gift = new GiftProduct();
        gift.setStock(0);

        addFormAttributes(model, session, gift, false);

        return "admin/gift-form";
    }

    // OPEN EDIT GIFT FORM

    @GetMapping("/admin/gifts/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        GiftProduct gift = giftRepository
                .findById(id)
                .orElse(null);

        if (gift == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gift was not found."
            );

            return "redirect:/admin/gifts";
        }

        addFormAttributes(model, session, gift, true);

        return "admin/gift-form";
    }

    // ADD NEW GIFT OR UPDATE EXISTING GIFT

    @PostMapping("/admin/gifts/save")
    public String saveGift(

            @RequestParam(name = "id", required = false)
            Long id,

            @RequestParam("name")
            String name,

            @RequestParam("category")
            String category,

            @RequestParam("price")
            BigDecimal price,

            @RequestParam(name = "description", required = false)
            String description,

            @RequestParam(name = "stock", defaultValue = "0")
            Integer stock,

            @RequestParam(name = "image", required = false)
            MultipartFile image,

            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        boolean editing = id != null;

        GiftProduct existingGift = editing
                ? giftRepository.findById(id).orElse(null)
                : null;

        if (editing && existingGift == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gift record was not found."
            );

            return "redirect:/admin/gifts";
        }

        GiftProduct formGift = new GiftProduct();

        formGift.setId(id);

        formGift.setName(
                name == null ? "" : name.trim()
        );

        formGift.setCategory(
                category == null ? "" : category.trim()
        );

        formGift.setPrice(price);

        formGift.setDescription(
                description == null ? "" : description.trim()
        );

        formGift.setStock(stock);

        if (existingGift != null) {
            formGift.setImagePath(existingGift.getImagePath());
        }

        // VALIDATE NAME

        if (formGift.getName().isBlank()) {

            return showFormError(
                    model, session, formGift, editing,
                    "Please enter the gift name."
            );
        }

        // VALIDATE CATEGORY

        if (!CATEGORIES.contains(formGift.getCategory())) {

            return showFormError(
                    model, session, formGift, editing,
                    "Please select a valid gift category."
            );
        }

        // VALIDATE PRICE

        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0) {

            return showFormError(
                    model, session, formGift, editing,
                    "Gift price must be greater than zero."
            );
        }

        // VALIDATE STOCK

        if (stock == null || stock < 0) {

            return showFormError(
                    model, session, formGift, editing,
                    "Stock cannot be negative."
            );
        }

        // NEW GIFT MUST HAVE AN IMAGE

        if (!editing && (image == null || image.isEmpty())) {

            return showFormError(
                    model, session, formGift, false,
                    "Please select a gift image."
            );
        }

        String newImagePath = null;

        String oldImagePath = existingGift == null
                ? null
                : existingGift.getImagePath();

        try {

            // UPLOAD IMAGE

            if (image != null && !image.isEmpty()) {

                newImagePath = imageStorageService.store(image);
            }

            GiftProduct giftToSave = editing
                    ? existingGift
                    : new GiftProduct();

            giftToSave.setName(formGift.getName());
            giftToSave.setCategory(formGift.getCategory());
            giftToSave.setPrice(formGift.getPrice());
            giftToSave.setDescription(formGift.getDescription());
            giftToSave.setStock(formGift.getStock());

            if (newImagePath != null) {
                giftToSave.setImagePath(newImagePath);
            }

            giftRepository.saveAndFlush(giftToSave);

            // DELETE OLD IMAGE AFTER SUCCESSFUL UPDATE

            if (newImagePath != null
                    && oldImagePath != null
                    && !oldImagePath.equals(newImagePath)) {

                imageStorageService.delete(oldImagePath);
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    editing
                            ? "Gift updated successfully!"
                            : "New gift added successfully!"
            );

            return "redirect:/admin/gifts";

        } catch (IllegalArgumentException exception) {

            if (newImagePath != null) {
                imageStorageService.delete(newImagePath);
            }

            return showFormError(
                    model, session, formGift, editing,
                    exception.getMessage()
            );

        } catch (IOException exception) {

            if (newImagePath != null) {
                imageStorageService.delete(newImagePath);
            }

            return showFormError(
                    model, session, formGift, editing,
                    "Image upload failed. Please select another image."
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            if (newImagePath != null) {
                imageStorageService.delete(newImagePath);
            }

            return showFormError(
                    model, session, formGift, editing,
                    "Gift could not be saved. Check the database and image settings."
            );
        }
    }

    // DELETE GIFT

    @PostMapping("/admin/gifts/{id}/delete")
    public String deleteGift(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        GiftProduct gift = giftRepository
                .findById(id)
                .orElse(null);

        if (gift == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gift was not found."
            );

            return "redirect:/admin/gifts";
        }

        String imagePath = gift.getImagePath();

        try {

            giftRepository.delete(gift);
            giftRepository.flush();

            if (imagePath != null) {
                imageStorageService.delete(imagePath);
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Gift deleted successfully!"
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gift could not be deleted. Check the database."
            );
        }

        return "redirect:/admin/gifts";
    }
}