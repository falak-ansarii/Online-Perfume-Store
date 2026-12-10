package com.onlineperfumehub.controller;

import com.onlineperfumehub.entity.GiftProduct;
import com.onlineperfumehub.repository.GiftProductRepository;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerGiftApiController {

    private final GiftProductRepository giftRepository;

    public CustomerGiftApiController(
            GiftProductRepository giftRepository) {

        this.giftRepository = giftRepository;

    }

    @GetMapping("/api/customer-gifts")
    public List<GiftProduct> getCustomerGifts() {

        return giftRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );

    }

}