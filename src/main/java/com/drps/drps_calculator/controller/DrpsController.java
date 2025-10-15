package com.drps.drps_calculator.controller;

import com.drps.drps_calculator.model.DrpsInput;
import com.drps.drps_calculator.model.ReplicationStrategy;
import com.drps.drps_calculator.service.DrpsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drps")
public class DrpsController {

    private final DrpsService drpsService;

    @Autowired
    public DrpsController(DrpsService drpsService) {
        this.drpsService = drpsService;
    }

    @PostMapping("/calculate")
    public List<ReplicationStrategy> calculateStrategies(@RequestBody DrpsInput input) {
        // The service now returns a List of strategies (Cost, Latency, Balanced)
        return drpsService.calculateStrategies(input);
    }
}