package com.ag.tripplanner.model;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Meal(
        String type,
        String name,
        String address,
        Location location,
        String description,
        int estimatedCost
) {
}
