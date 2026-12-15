package com.ag.tripplanner.model;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TripPlan(
      String city,
      String startDate,
      String endDate,
      List<DayPlan> days,
      List<WeatherInfo> weatherInfo,
      String overallSuggestions,
      Budget budget
) {
//    city: str
//    start_date: str
//    end_date: str
//    days: List[DayPlan]
//    weather_info: List[WeatherInfo] = []
//    overall_suggestions: str
//    budget: Optional[Budget] = None
    public TripPlan {
        if (weatherInfo == null) weatherInfo = List.of();
    }
}
