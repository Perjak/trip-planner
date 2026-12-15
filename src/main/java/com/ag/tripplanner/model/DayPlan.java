package com.ag.tripplanner.model;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record DayPlan(
        String date,
        int dayIndex,
        String description,
        String transportation,
        String accommodation,
        Hotel hotel,
        List<Attraction> attractions,
        List<Meal> meals
) {
//    date: str
//    day_index: int
//    description: str
//    transportation: str
//    accommodation: str
//    hotel: Optional[Hotel] = None
//    attractions: List[Attraction] = []
//    meals: List[Meal] = []
    public DayPlan {
        if (attractions == null) attractions = List.of();
        if (meals == null) meals = List.of();
    }
}
