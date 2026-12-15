package com.ag.tripplanner.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TripRequest(
        @NotBlank
        String city,

        @NotBlank
        String startDate,

        @NotBlank
        String endDate,

        @Min(1) @Max(30)
        int travelDays,

        @NotBlank
        String transportation,

        @NotBlank
        String accommodation,
        String freeTextInput,
        List<String> preferences) {
    public TripRequest {          // 注意：没有括号参数列表，这就是紧凑构造器
        if (freeTextInput == null) freeTextInput = "";
        if (preferences == null) preferences = List.of();
    }
}
