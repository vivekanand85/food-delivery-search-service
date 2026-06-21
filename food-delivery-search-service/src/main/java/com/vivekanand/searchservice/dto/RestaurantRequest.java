package com.vivekanand.searchservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Inbound request shape for seeding/creating a restaurant in the index.
 * Kept separate from the Restaurant ES document on purpose — never expose
 * your persistence/index model directly as your API contract. If the ES
 * mapping changes later (e.g. you rename a field for indexing reasons),
 * your API contract shouldn't have to change with it.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    private String name;

    @NotBlank(message = "Cuisine is required")
    private String cuisine;

    @NotNull(message = "Average rating is required")
    private Double avgRating;

    @NotNull(message = "Price range is required")
    private Integer priceRange;

    private boolean isOpen;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotEmpty(message = "At least one menu item is required")
    @Valid
    private List<MenuItemRequest> menuItems;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuItemRequest {

        @NotBlank(message = "Menu item name is required")
        private String name;

        @NotNull(message = "Price is required")
        private Double price;

        private boolean veg;
    }
}
