package com.vivekanand.searchservice.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vivekanand.searchservice.document.Restaurant;
import com.vivekanand.searchservice.dto.RestaurantRequest;
import com.vivekanand.searchservice.service.RestaurantIndexingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantSeedController {

    private final RestaurantIndexingService indexingService;

    @PostMapping
    public ResponseEntity<Restaurant> seedRestaurant(@Valid @RequestBody RestaurantRequest request) {
        Restaurant saved = indexingService.indexRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}

