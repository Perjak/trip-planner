package com.ag.tripplanner.model.amap.response.geo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoRes(
        String status,
        String info,
        String infocode,
        String count,
        List<GeoCode> geocodes
) {
}
