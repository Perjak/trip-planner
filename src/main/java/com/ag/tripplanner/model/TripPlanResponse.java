package com.ag.tripplanner.model;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TripPlanResponse(
        boolean success,
        String message,
        TripPlan data
) {
    public TripPlanResponse {
        if (message == null) message = "";
    }
}
