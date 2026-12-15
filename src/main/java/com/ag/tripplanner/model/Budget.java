package com.ag.tripplanner.model;


import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Budget(
        int totalAttractions,
        int totalHotels,
        int totalMeals,
        int totalTransportation,
        int total) {
}
