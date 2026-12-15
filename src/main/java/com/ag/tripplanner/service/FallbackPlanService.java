package com.ag.tripplanner.service;

import com.ag.tripplanner.model.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class FallbackPlanService {
    public TripPlan createFallback(TripRequest request) {
        LocalDate start = LocalDate.parse(request.startDate());

        List<DayPlan> days = new ArrayList<>();
        for (int i = 0; i < request.travelDays(); i++) {
            String date = start.plusDays(i).toString();
            days.add(new DayPlan(
                    date, i,
                    "第 " + (i + 1) + " 天行程（临时占位）",
                    request.transportation(), request.accommodation(),
                    null,                                    // hotel
                    List.of(),                     // attractions
                    List.of()                         // meals
            ));
        }
        return new TripPlan(
                request.city(), request.startDate(), request.endDate(),
                days, List.of(),
                "生成服务暂时繁忙,当前为占位计划,请稍后重试或调整出行需求。",
                null);                                       // budget
    }

}
