package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Perfume;
import com.onlineperfumehub.entity.GiftProduct;

import com.onlineperfumehub.repository.PerfumeRepository;
import com.onlineperfumehub.repository.GiftProductRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueSyncController {

    private final PerfumeRepository perfumeRepository;
    private final GiftProductRepository giftRepository;

    public CatalogueSyncController(
            PerfumeRepository perfumeRepository,
            GiftProductRepository giftRepository) {

        this.perfumeRepository = perfumeRepository;
        this.giftRepository = giftRepository;
    }

    // ==========================================
    // SYNCHRONIZE PERFUME COLLECTION
    // ==========================================

    @PostMapping("/sync-perfumes")
    public ResponseEntity<String> syncPerfumes(
            @RequestBody List<Map<String, Object>> products) {

        if (products == null || products.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("No perfume products received.");
        }

        int added = 0;
        int skipped = 0;

        for (Map<String, Object> item : products) {

            if (item == null) {
                skipped++;
                continue;
            }

            String name = value(item, "name");
            String brand = value(item, "brand");
            String category = value(item, "category");
            String description = value(item, "description");
            String imagePath = image(item);

            BigDecimal price = number(item.get("price"));

            int stock = stock(item.get("stock"));

            if (name.isBlank()
                    || brand.isBlank()
                    || category.isBlank()
                    || price.compareTo(BigDecimal.ZERO) <= 0) {

                skipped++;
                continue;
            }

            boolean exists =
                    perfumeRepository
                    .existsByNameIgnoreCaseAndBrandIgnoreCaseAndCategoryIgnoreCase(
                            name,
                            brand,
                            category
                    );

            if (exists) {
                skipped++;
                continue;
            }

            Perfume perfume = new Perfume();

            perfume.setName(name);
            perfume.setBrand(brand);
            perfume.setCategory(category);
            perfume.setPrice(price);
            perfume.setStock(stock);
            perfume.setDescription(description);
            perfume.setImagePath(imagePath);

            perfumeRepository.save(perfume);

            added++;
        }

        return ResponseEntity.ok(
                "Perfume synchronization completed. Added: "
                        + added + ", Skipped: " + skipped
        );
    }

    // ==========================================
    // SYNCHRONIZE GIFT COLLECTION
    // ==========================================

    @PostMapping("/sync-gifts")
    public ResponseEntity<String> syncGifts(
            @RequestBody List<Map<String, Object>> products) {

        if (products == null || products.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("No gift products received.");
        }

        int added = 0;
        int skipped = 0;

        for (Map<String, Object> item : products) {

            if (item == null) {
                skipped++;
                continue;
            }

            String name = value(item, "name");
            String category = value(item, "category");
            String description = value(item, "description");
            String imagePath = image(item);

            BigDecimal price = number(item.get("price"));

            int stock = stock(item.get("stock"));

            if (name.isBlank()
                    || category.isBlank()
                    || price.compareTo(BigDecimal.ZERO) <= 0) {

                skipped++;
                continue;
            }

            boolean exists =
                    giftRepository
                    .existsByNameIgnoreCaseAndCategoryIgnoreCase(
                            name,
                            category
                    );

            if (exists) {
                skipped++;
                continue;
            }

            GiftProduct gift = new GiftProduct();

            gift.setName(name);
            gift.setCategory(category);
            gift.setPrice(price);
            gift.setStock(stock);
            gift.setDescription(description);
            gift.setImagePath(imagePath);

            giftRepository.save(gift);

            added++;
        }

        return ResponseEntity.ok(
                "Gift synchronization completed. Added: "
                        + added + ", Skipped: " + skipped
        );
    }

    // ==========================================
    // READ TEXT VALUES
    // ==========================================

    private String value(
            Map<String, Object> item,
            String key) {

        Object result = item.get(key);

        return result == null
                ? ""
                : result.toString().trim();
    }

    // ==========================================
    // CONVERT PRICE
    // ==========================================

    private BigDecimal number(Object value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        try {
            return new BigDecimal(value.toString().trim());

        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // ==========================================
    // CONVERT STOCK
    // ==========================================

    private int stock(Object value) {

        if (value == null) {
            return 20;
        }

        try {
            int quantity = Integer.parseInt(
                    value.toString().trim()
            );

            return Math.max(0, quantity);

        } catch (NumberFormatException e) {
            return 20;
        }
    }

    // ==========================================
    // READ IMAGE PATH
    // ==========================================

    private String image(Map<String, Object> item) {

        String imagePath = value(item, "imagePath");

        if (imagePath.isBlank()) {
            imagePath = value(item, "image");
        }

        return imagePath;
    }
}