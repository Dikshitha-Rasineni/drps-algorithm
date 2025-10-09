package com.drps.drps_calculator.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReplicationStrategy {
    private String strategyName;
    private int recommendedEdgeReplicas;
    private int recommendedCoreReplicas;
    private String consistencyModel; // e.g., Strong, Eventual
    private double estimatedLatencyMs;
    private double estimatedCostPerMonth;
    private String rationale;
    private double costScore;      // New: For plotting trade-offs
    private double latencyScore;   // New: For plotting trade-offs
}