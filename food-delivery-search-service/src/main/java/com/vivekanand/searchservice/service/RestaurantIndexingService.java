package com.vivekanand.searchservice.service;


import com.vivekanand.searchservice.document.MenuItem;
import com.vivekanand.searchservice.document.Restaurant;
import com.vivekanand.searchservice.dto.RestaurantRequest;
import com.vivekanand.searchservice.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Handles writing restaurant data INTO the ES index.
 *
 * Today: called directly by a REST controller (manual seed path) for
 * local testing.
 *
 * Next step (not yet built): this same indexRestaurant() method will
 * instead be called by a Kafka @KafkaListener consuming
 * "restaurant.menu.updated" events — the production path where
 * Postgres (source of truth) -> Outbox -> Kafka -> this service -> ES.
 *
 * Keeping the indexing logic in its own service (not inline in the
 * controller or the Kafka listener) means BOTH paths reuse the exact
 * same code — no duplicated mapping logic between "manual seed" and
 * "real event-driven indexing".
 */
@Service
@RequiredArgsConstructor
public class RestaurantIndexingService {

    private final RestaurantRepository restaurantRepository;

    public Restaurant indexRestaurant(RestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .id(UUID.randomUUID().toString()) // stand-in for real Postgres restaurant_id
                .name(request.getName())
                .cuisine(request.getCuisine())
                .avgRating(request.getAvgRating())
                .priceRange(request.getPriceRange())
                .isOpen(request.isOpen())
                .location(new GeoPoint(request.getLatitude(), request.getLongitude()))
                .menuItems(toMenuItems(request.getMenuItems()))
                .build();

        return restaurantRepository.save(restaurant);
    }

    private List<MenuItem> toMenuItems(List<RestaurantRequest.MenuItemRequest> items) {
        return items.stream()
                .map(item -> MenuItem.builder()
                        .name(item.getName())
                        .price(item.getPrice())
                        .veg(item.isVeg())
                        .build())
                .collect(Collectors.toList());
    }
}


