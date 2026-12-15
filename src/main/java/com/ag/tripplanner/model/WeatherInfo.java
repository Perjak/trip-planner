package com.ag.tripplanner.model;

import com.ag.tripplanner.converter.TemperatureConverter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record WeatherInfo(
        String date,
        String dayWeather,
        String nightWeather,
        @JsonDeserialize(converter = TemperatureConverter.class)
        int dayTemp,
        @JsonDeserialize(converter = TemperatureConverter.class)
        int nightTemp,
        String windDirection,
        String windPower
) {

//    date: str
//    day_weather: str = ""        # 白天天气
//    night_weather: str = ""      # 夜间天气
//    day_temp: Union[int, str] = 0    # ⭐ 有个清洗器：'25°C' → 25
//    night_temp: Union[int, str] = 0  # ⭐ 同上
//    wind_direction: str = ""
//    wind_power: str = ""
}
