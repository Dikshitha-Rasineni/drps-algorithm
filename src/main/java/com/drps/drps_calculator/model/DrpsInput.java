package com.drps.drps_calculator.model;

import lombok.Data; 

@Data
public class DrpsInput {
    private int numTotalNodes;      // Total nodes available
    private int numEdgeNodes;       // Nodes closer to the user (e.g., CDN POPs)
    private double dataSizeGB;
    private double updateFrequencyPerSecond; // Writes/Updates
    private double queryFrequencyPerSecond;  // Reads
    private double maxLatencyMs;
    private String priority; // e.g., "COST", "LATENCY"
}