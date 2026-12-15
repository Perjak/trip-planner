package com.ag.tripplanner.controller;

import com.ag.tripplanner.model.TripPlan;
import com.ag.tripplanner.model.TripPlanResponse;
import com.ag.tripplanner.model.TripRequest;
import com.ag.tripplanner.service.TripPlannerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trip")
public class TripController {

    @Autowired
    private TripPlannerService tripPlannerService;

    @PostMapping("/plan")
    public TripPlanResponse plan(@Valid @RequestBody TripRequest request) {
        TripPlan plan = tripPlannerService.plan(request);
        return new TripPlanResponse(true, "旅行计划生成成功", plan);
    }

    @GetMapping("/health")
    public String health() {
        return "service is running";
    }

}
