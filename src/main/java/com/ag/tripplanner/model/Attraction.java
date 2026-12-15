package com.ag.tripplanner.model;

import jakarta.validation.constraints.NotBlank;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Attraction(
        @NotBlank
        String name,
        @NotBlank
        String address,
        Location location,
        int visitDuration,
        @NotBlank
        String description,
        String category,
        Double rating,
        List<String> photos,
        String poiId,
        String imageUrl,
        int ticketPrice
) {
    public Attraction {
        if (photos == null ) {
            photos = List.of();
        }
        if (category == null ) category = "景点";
        if (poiId == null ) poiId = "";
    }
}
