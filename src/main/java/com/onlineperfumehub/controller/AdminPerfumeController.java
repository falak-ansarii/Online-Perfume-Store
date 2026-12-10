package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Perfume;
import com.onlineperfumehub.entity.User;

import com.onlineperfumehub.repository.PerfumeRepository;
import com.onlineperfumehub.service.PerfumeImageStorageService;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

import java.math.BigDecimal;

import java.util.List;
import java.util.Locale;

@Controller
public class AdminPerfumeController {

    private final PerfumeRepository perfumeRepository;

    private final PerfumeImageStorageService imageStorageService;


    private static final List<String> CATEGORIES = List.of(
            "Women's",
            "Men's",
            "Unisex",
            "Floral",
            "Oud",
            "Premium",
            "Other"
    );


    public AdminPerfumeController(
            PerfumeRepository perfumeRepository,
            PerfumeImageStorageService imageStorageService) {

        this.perfumeRepository = perfumeRepository;

        this.imageStorageService = imageStorageService;

    }


    // -----------------------------------------------------
    // ADMIN AUTHENTICATION CHECK
    // -----------------------------------------------------

    private boolean isAdmin(HttpSession session) {

        Object loggedInUser =
                session.getAttribute("loggedInUser");

        if (!(loggedInUser instanceof User)) {
            return false;
        }

        User user = (User) loggedInUser;

        return user.getRole() != null
                && user.getRole().equalsIgnoreCase("ADMIN");

    }


    private String adminName(HttpSession session) {

        Object loggedInUser =
                session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {

            User user = (User) loggedInUser;

            if (user.getFullName() != null) {
                return user.getFullName();
            }

        }

        return "Admin";

    }


    private void addFormAttributes(
            Model model,
            HttpSession session,
            Perfume perfume,
            boolean isEdit) {

        model.addAttribute("perfume", perfume);

        model.addAttribute("categories", CATEGORIES);

        model.addAttribute("isEdit", isEdit);

        model.addAttribute("adminName", adminName(session));

    }


    private String showFormError(
            Model model,
            HttpSession session,
            Perfume perfume,
            boolean isEdit,
            String message) {

        addFormAttributes(
                model,
                session,
                perfume,
                isEdit
        );

        model.addAttribute("error", message);

        return "admin/perfume-form";

    }


    // -----------------------------------------------------
    // READ: SHOW ALL PERFUMES
    // URL: /admin/perfumes
    // -----------------------------------------------------

    @GetMapping("/admin/perfumes")
    public String showPerfumes(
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

        List<Perfume> allPerfumes =
                perfumeRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "id")
                );

        List<Perfume> filteredPerfumes =
                allPerfumes.stream()
                        .filter(perfume -> {

                            if (searchText.isBlank()) {
                                return true;
                            }

                            return containsIgnoreCase(
                                        perfume.getName(),
                                        searchText
                                    )
                                    || containsIgnoreCase(
                                        perfume.getBrand(),
                                        searchText
                                    )
                                    || containsIgnoreCase(
                                        perfume.getCategory(),
                                        searchText
                                    );

                        })
                        .toList();

        model.addAttribute(
                "perfumes",
                filteredPerfumes
        );

        model.addAttribute(
                "q",
                searchText
        );

        model.addAttribute(
                "totalPerfumes",
                allPerfumes.size()
        );

        model.addAttribute(
                "adminName",
                adminName(session)
        );

        return "admin/perfumes";

    }


    private boolean containsIgnoreCase(
            String value,
            String query) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(query.toLowerCase(Locale.ROOT));

    }


    // -----------------------------------------------------
    // CREATE: OPEN ADD PERFUME FORM
    // URL: /admin/perfumes/new
    // -----------------------------------------------------

    @GetMapping("/admin/perfumes/new")
    public String showCreateForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Perfume perfume = new Perfume();

        perfume.setStock(0);

        addFormAttributes(
                model,
                session,
                perfume,
                false
        );

        return "admin/perfume-form";

    }


    // -----------------------------------------------------
    // UPDATE: OPEN EDIT PERFUME FORM
    // URL: /admin/perfumes/{id}/edit
    // -----------------------------------------------------

    @GetMapping("/admin/perfumes/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Perfume perfume = perfumeRepository
                .findById(id)
                .orElse(null);

        if (perfume == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Perfume was not found."
            );

            return "redirect:/admin/perfumes";

        }

        addFormAttributes(
                model,
                session,
                perfume,
                true
        );

        return "admin/perfume-form";

    }


    // -----------------------------------------------------
    // CREATE OR UPDATE PERFUME
    // URL: POST /admin/perfumes/save
    // -----------------------------------------------------

    @PostMapping("/admin/perfumes/save")
    public String savePerfume(
            @RequestParam(name = "id", required = false)
            Long id,

            @RequestParam("name")
            String name,

            @RequestParam("brand")
            String brand,

            @RequestParam("category")
            String category,

            @RequestParam("price")
            BigDecimal price,

            @RequestParam("stock")
            Integer stock,

            @RequestParam(
                    name = "description",
                    required = false
            )
            String description,

            @RequestParam(
                    name = "image",
                    required = false
            )
            MultipartFile image,

            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        boolean editing = id != null;

        Perfume existingPerfume = null;

        if (editing) {

            existingPerfume = perfumeRepository
                    .findById(id)
                    .orElse(null);

            if (existingPerfume == null) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Perfume record was not found."
                );

                return "redirect:/admin/perfumes";

            }

        }


        // Prepare the form object so validation errors
        // can return the entered information to the page.

        Perfume formPerfume = new Perfume();

        formPerfume.setId(id);

        formPerfume.setName(name == null ? "" : name.trim());

        formPerfume.setBrand(brand == null ? "" : brand.trim());

        formPerfume.setCategory(
                category == null ? "" : category.trim()
        );

        formPerfume.setPrice(price);

        formPerfume.setStock(stock);

        formPerfume.setDescription(
                description == null ? "" : description.trim()
        );

        if (existingPerfume != null) {

            formPerfume.setImagePath(
                    existingPerfume.getImagePath()
            );

        }


        // Validate required text fields.

        if (formPerfume.getName().isBlank()
                || formPerfume.getBrand().isBlank()
                || formPerfume.getCategory().isBlank()) {

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Please fill in the perfume name, brand and category."
            );

        }


        // Validate category.

        if (!CATEGORIES.contains(formPerfume.getCategory())) {

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Please select a valid perfume category."
            );

        }


        // Validate price.

        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0) {

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Perfume price must be greater than zero."
            );

        }


        // Validate stock.

        if (stock == null || stock < 0) {

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Stock cannot be negative."
            );

        }


        // Validate description length.

        if (formPerfume.getDescription() != null
                && formPerfume.getDescription().length() > 10000) {

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Description is too long."
            );

        }


        String newlyUploadedImage = null;

        String oldImage = existingPerfume == null
                ? null
                : existingPerfume.getImagePath();


        try {

            // Upload image only when a new file was selected.
            // If no file was selected during editing,
            // the old image will be retained.

            if (image != null && !image.isEmpty()) {

                newlyUploadedImage =
                        imageStorageService.store(image);

            }


            Perfume perfumeToSave;

            if (editing) {

                perfumeToSave = existingPerfume;

            } else {

                perfumeToSave = new Perfume();

            }


            perfumeToSave.setName(formPerfume.getName());

            perfumeToSave.setBrand(formPerfume.getBrand());

            perfumeToSave.setCategory(
                    formPerfume.getCategory()
            );

            perfumeToSave.setPrice(formPerfume.getPrice());

            perfumeToSave.setStock(formPerfume.getStock());

            perfumeToSave.setDescription(
                    formPerfume.getDescription()
            );


            if (newlyUploadedImage != null) {

                perfumeToSave.setImagePath(
                        newlyUploadedImage
                );

            }


            perfumeRepository.saveAndFlush(perfumeToSave);


            // Remove the old image only after the database save succeeds.

            if (newlyUploadedImage != null
                    && oldImage != null
                    && !oldImage.equals(newlyUploadedImage)) {

                imageStorageService.delete(oldImage);

            }


            if (editing) {

                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Perfume updated successfully!"
                );

            } else {

                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "New perfume added successfully!"
                );

            }

            return "redirect:/admin/perfumes";


        } catch (IllegalArgumentException exception) {

            if (newlyUploadedImage != null) {
                imageStorageService.delete(newlyUploadedImage);
            }

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    exception.getMessage()
            );


        } catch (IOException exception) {

            if (newlyUploadedImage != null) {
                imageStorageService.delete(newlyUploadedImage);
            }

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Image could not be uploaded. Please try another image."
            );


        } catch (Exception exception) {

            if (newlyUploadedImage != null) {
                imageStorageService.delete(newlyUploadedImage);
            }

            return showFormError(
                    model,
                    session,
                    formPerfume,
                    editing,
                    "Perfume could not be saved. Please check the details and database."
            );

        }

    }


    // -----------------------------------------------------
    // DELETE PERFUME
    // URL: POST /admin/perfumes/{id}/delete
    // -----------------------------------------------------

    @PostMapping("/admin/perfumes/{id}/delete")
    public String deletePerfume(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Perfume perfume = perfumeRepository
                .findById(id)
                .orElse(null);

        if (perfume == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Perfume was not found."
            );

            return "redirect:/admin/perfumes";

        }

        String imagePath = perfume.getImagePath();

        try {

            perfumeRepository.delete(perfume);

            perfumeRepository.flush();

            if (imagePath != null) {
                imageStorageService.delete(imagePath);
            }

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Perfume deleted successfully!"
            );

        } catch (Exception exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Perfume could not be deleted. Please check the database."
            );

        }

        return "redirect:/admin/perfumes";

    }

}