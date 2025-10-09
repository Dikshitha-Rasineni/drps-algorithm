package com.drps.drps_calculator.service;

import com.drps.drps_calculator.model.DrpsInput;
import com.drps.drps_calculator.model.ReplicationStrategy;
import org.springframework.stereotype.Service;

@Service
public class DrpsService {

    public ReplicationStrategy calculateStrategy(DrpsInput input) {
        // --- 1. Determine Consistency Model and Base Replication Factor (R) ---
        // High write rate and strict latency usually demands stronger consistency and more replicas
        int baseReplicas = (int) Math.ceil((input.getDataSizeGB() / 100.0) * 2 + (input.getUpdateFrequencyPerSecond() / 50.0));
        baseReplicas = Math.min(baseReplicas, input.getNumTotalNodes());
        baseReplicas = Math.max(baseReplicas, 3); // Minimum 3 replicas for availability

        String consistencyModel = "Eventual";
        if (input.getUpdateFrequencyPerSecond() > 100 || input.getMaxLatencyMs() < 20) {
            consistencyModel = "Strong (Paxos/Raft)";
        }

        // --- 2. Determine Node Distribution (Edge vs. Core) ---
        int totalReplicas = baseReplicas;
        int coreNodes = input.getNumTotalNodes() - input.getNumEdgeNodes();
        
        int edgeReplicas = 0;
        int coreReplicas = 0;

        // If system is Read-Heavy (reads >> writes), prioritize Edge nodes for low read latency
        if (input.getQueryFrequencyPerSecond() > input.getUpdateFrequencyPerSecond() * 5 && input.getNumEdgeNodes() > 0) {
            edgeReplicas = Math.min((int) Math.ceil(totalReplicas * 0.6), input.getNumEdgeNodes());
            coreReplicas = totalReplicas - edgeReplicas;
        } else {
            // Write-Heavy or Balanced: Prioritize Core nodes for write consistency stability
            coreReplicas = Math.min((int) Math.ceil(totalReplicas * 0.6), coreNodes);
            edgeReplicas = totalReplicas - coreReplicas;
        }

        // --- 3. Estimate Cost and Latency ---
        // Assumptions: Edge nodes are slightly cheaper/less durable (cost: $40/month), Core nodes are more expensive (cost: $60/month)
        double estimatedCost = (edgeReplicas * 40.0) + (coreReplicas * 60.0) + (input.getDataSizeGB() * 1.5);

        // Latency: Edge reduces read latency, Core stability reduces write/consistency overhead
        double baseLatency = consistencyModel.equals("Strong (Paxos/Raft)") ? 20.0 : 10.0;
        double latencyAdjustment = (totalReplicas * 1.5) - (edgeReplicas * 0.8); // More edge nodes reduces overall latency

        double estimatedLatency = baseLatency + latencyAdjustment;
        
        // --- 4. Final Strategy Evaluation (Simplified Scoring) ---
        String strategyName = "Hybrid R=" + totalReplicas;
        String rationale = "Strategy chosen based on a " + input.getPriority().toLowerCase() + " priority.";

        // Latency Score (Lower is better): 1.0 if it meets max latency, higher if it fails
        double latencyScore = estimatedLatency > input.getMaxLatencyMs() ? 100.0 + estimatedLatency : estimatedLatency;
        
        // Cost Score (Lower is better): Cost value directly
        double costScore = estimatedCost;

        // --- 5. Return Optimized Strategy ---
        return ReplicationStrategy.builder()
                .strategyName(strategyName)
                .recommendedEdgeReplicas(edgeReplicas)
                .recommendedCoreReplicas(coreReplicas)
                .consistencyModel(consistencyModel)
                .estimatedLatencyMs(estimatedLatency)
                .estimatedCostPerMonth(estimatedCost)
                .rationale(rationale)
                .costScore(costScore)
                .latencyScore(latencyScore)
                .build();
    }
}