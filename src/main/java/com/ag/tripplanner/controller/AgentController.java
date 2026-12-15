package com.ag.tripplanner.controller;

import com.ag.tripplanner.agent.AttractionAgent;
import com.ag.tripplanner.agent.HotelAgent;
import com.ag.tripplanner.agent.WeatherAgent;
import com.ag.tripplanner.model.TripPlan;
import com.ag.tripplanner.model.TripPlanResponse;
import com.ag.tripplanner.model.TripRequest;
import com.ag.tripplanner.service.TripPlannerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AttractionAgent attractionAgent;
    @Autowired
    private WeatherAgent weatherAgent;
    @Autowired
    private HotelAgent hotelAgent;



    @GetMapping("/attraction")
    public Map<String, String> attraction(@RequestParam String city, @RequestParam String pref) {
        return Map.of("reply", attractionAgent.search(city, pref));
    }


    @GetMapping("/weather")
    public Map<String, String> weather(@RequestParam String city) {
        return Map.of("reply", weatherAgent.search(city));
    }

    @GetMapping("/hotel")
    public Map<String, String> hotel(@RequestParam String city, @RequestParam String type) {
        return Map.of("reply", hotelAgent.search(city,type));
    }
}
