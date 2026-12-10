package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.Offer;
import com.onlineperfumehub.repository.OfferRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerOfferApiController {

    private final OfferRepository offerRepository;

    public CustomerOfferApiController(
            OfferRepository offerRepository) {

        this.offerRepository = offerRepository;

    }

    @GetMapping("/api/customer-offers")
    public List<Offer> getCustomerOffers() {

        return offerRepository.findByActiveTrueOrderByIdDesc();

    }

}