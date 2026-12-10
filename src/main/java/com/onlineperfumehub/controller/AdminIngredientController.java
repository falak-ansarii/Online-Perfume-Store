package com.onlineperfumehub.controller;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.onlineperfumehub.entity.Perfume;
import com.onlineperfumehub.entity.PerfumeIngredientInfo;
import com.onlineperfumehub.entity.User;
import com.onlineperfumehub.repository.PerfumeIngredientInfoRepository;
import com.onlineperfumehub.repository.PerfumeRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminIngredientController {

    private final PerfumeIngredientInfoRepository repository;
    private final PerfumeRepository perfumeRepository;

    public AdminIngredientController(
            PerfumeIngredientInfoRepository repository,
            PerfumeRepository perfumeRepository) {

        this.repository = repository;
        this.perfumeRepository = perfumeRepository;
    }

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

    private void addAdminDetails(HttpSession session, Model model) {

        User admin = (User) session.getAttribute("loggedInUser");

        model.addAttribute("admin", admin);

        model.addAttribute(
                "adminName",
                admin.getFullName() != null
                        ? admin.getFullName()
                        : "Admin"
        );
    }

    // Fetch all perfumes using the same sorted method
    // used in AdminPerfumeController.

    private List<Perfume> getCurrentPerfumes() {

        List<Perfume> perfumes = perfumeRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

        System.out.println(
                "INGREDIENT MANAGEMENT - Total perfumes fetched: "
                        + perfumes.size()
        );

        perfumes.forEach(perfume ->
                System.out.println(
                        "Perfume ID: " + perfume.getId()
                                + " | Name: " + perfume.getName()
                                + " | Brand: " + perfume.getBrand()
                )
        );

        return perfumes;
    }

    private void addPerfumeList(Model model) {

        List<Perfume> perfumes = getCurrentPerfumes();

        model.addAttribute("perfumes", perfumes);
        model.addAttribute("totalPerfumes", perfumes.size());
    }

    private Set<String> getCurrentPerfumeNames() {

        return getCurrentPerfumes()
                .stream()
                .map(perfume ->
                        perfume.getName().trim().toLowerCase()
                )
                .collect(Collectors.toSet());
    }

    @GetMapping("/admin/ingredients")
    public String showIngredients(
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

        String search = query.trim();

        Set<String> currentPerfumeNames = getCurrentPerfumeNames();

        List<PerfumeIngredientInfo> ingredients;

        if (search.isEmpty()) {
            ingredients = repository.findAll();
        } else {
            ingredients =
                    repository.findByPerfumeNameContainingIgnoreCase(search);
        }

        ingredients = ingredients.stream()
                .filter(ingredient ->
                        ingredient.getPerfumeName() != null
                        && currentPerfumeNames.contains(
                                ingredient.getPerfumeName()
                                        .trim()
                                        .toLowerCase()
                        )
                )
                .collect(Collectors.toList());

        addAdminDetails(session, model);

        model.addAttribute("ingredients", ingredients);
        model.addAttribute("q", search);
        model.addAttribute("totalIngredients", ingredients.size());

        return "admin/ingredients";
    }

    @GetMapping("/admin/ingredients/new")
    public String addIngredientForm(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        addAdminDetails(session, model);
        addPerfumeList(model);

        model.addAttribute(
                "ingredient",
                new PerfumeIngredientInfo()
        );

        model.addAttribute("isEdit", false);

        return "admin/ingredient-form";
    }

    @GetMapping("/admin/ingredients/{id}/edit")
    public String editIngredientForm(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Optional<PerfumeIngredientInfo> optional =
                repository.findById(id);

        if (optional.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Ingredient record not found."
            );

            return "redirect:/admin/ingredients";
        }

        addAdminDetails(session, model);
        addPerfumeList(model);

        model.addAttribute("ingredient", optional.get());
        model.addAttribute("isEdit", true);

        return "admin/ingredient-form";
    }

    @PostMapping("/admin/ingredients/save")
    public String saveIngredient(
            @ModelAttribute("ingredient")
            PerfumeIngredientInfo ingredient,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        if (ingredient.getPerfumeName() == null
                || ingredient.getPerfumeName().trim().isEmpty()) {

            addAdminDetails(session, model);
            addPerfumeList(model);

            model.addAttribute("ingredient", ingredient);
            model.addAttribute("isEdit", ingredient.getId() != null);
            model.addAttribute("error", "Please select a perfume.");

            return "admin/ingredient-form";
        }

        String selectedPerfume = ingredient.getPerfumeName().trim();

        boolean perfumeExists = getCurrentPerfumes()
                .stream()
                .anyMatch(perfume ->
                        perfume.getName().equalsIgnoreCase(selectedPerfume)
                );

        if (!perfumeExists) {

            addAdminDetails(session, model);
            addPerfumeList(model);

            model.addAttribute("ingredient", ingredient);
            model.addAttribute("isEdit", ingredient.getId() != null);

            model.addAttribute(
                    "error",
                    "Selected perfume does not exist. Please select an existing perfume."
            );

            return "admin/ingredient-form";
        }

        ingredient.setPerfumeName(selectedPerfume);

        if (ingredient.getVerificationStatus() == null
                || ingredient.getVerificationStatus().isBlank()) {

            ingredient.setVerificationStatus("NOT_VERIFIED");
        }

        try {

            repository.save(ingredient);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Ingredient information saved successfully!"
            );

        } catch (DataIntegrityViolationException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Ingredient information for this perfume already exists."
            );
        }

        return "redirect:/admin/ingredients";
    }

    @PostMapping("/admin/ingredients/{id}/delete")
    public String deleteIngredient(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        if (repository.existsById(id)) {

            repository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Ingredient information deleted successfully!"
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Ingredient record not found."
            );
        }

        return "redirect:/admin/ingredients";
    }
}