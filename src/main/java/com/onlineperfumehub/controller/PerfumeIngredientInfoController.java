package com.onlineperfumehub.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlineperfumehub.entity.PerfumeIngredientInfo;
import com.onlineperfumehub.repository.PerfumeIngredientInfoRepository;

@RestController
@RequestMapping("/api/perfume-ingredients")
public class PerfumeIngredientInfoController {

    private final PerfumeIngredientInfoRepository repository;

    public PerfumeIngredientInfoController(
            PerfumeIngredientInfoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{perfumeName}")
    public ResponseEntity<PerfumeIngredientInfo> getPerfumeIngredients(
            @PathVariable("perfumeName") String perfumeName) {

        Optional<PerfumeIngredientInfo> perfume =
                repository.findByPerfumeNameIgnoreCase(perfumeName);

        if (perfume.isPresent()) {
            return ResponseEntity.ok(perfume.get());
        }

        return ResponseEntity.<PerfumeIngredientInfo>notFound().build();
    }
}