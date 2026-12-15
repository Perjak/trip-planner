package com.ag.tripplanner.model;

import jakarta.validation.constraints.NotBlank;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Hotel(
        @NotBlank
        String name,
        String address,
        Location location,
        String priceRange,
        String rating,
        String distance,
        String type,
        int estimatedCost

) {
        public Hotel {
                if (address == null) address = "";
                if (priceRange == null) priceRange = "";
                if (distance == null) distance = "";
                if (type == null) type = "";
        }

}
