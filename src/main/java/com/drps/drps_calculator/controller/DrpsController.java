package com.drps.drps_calculator.controller;

import com.drps.drps_calculator.model.DrpsInput;
import com.drps.drps_calculator.model.ReplicationStrategy;
import com.drps.drps_calculator.service.DrpsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drps")
@CrossOrigin(origins = "*") 
public class DrpsController {

    @Autowired
    private DrpsService drpsService;

    @PostMapping("/calculate")
    public ReplicationStrategy calculateStrategy(@RequestBody DrpsInput input) {
        return drpsService.calculateStrategy(input);
    }
}