package com.drps.drps_calculator.service;

import com.drps.drps_calculator.model.DrpsInput;
import com.drps.drps_calculator.model.ReplicationStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DrpsService {

    /**
     * Calculates multiple replication strategies (Cost, Latency, Balanced) 
     * and returns them as a list for trade-off visualization.
     */
    public List<ReplicationStrategy> calculateStrategies(DrpsInput input) {
        List<ReplicationStrategy> strategies = new ArrayList<>();

        // Base costs and factors (simplified assumptions)
        final double COST_PER_EDGE_NODE = 30.0;
        final double COST_PER_CORE_NODE = 70.0;
        final double LATENCY_PER_EDGE = 15.0; // Low latency factor
        final double LATENCY_PER_CORE = 40.0; // High latency factor, but more stable

        int coreNodesAvailable = input.getNumTotalNodes() - input.getNumEdgeNodes();
        
        // --- Strategy 1: Latency-Optimized (Max Edge Nodes) ---
        strategies.add(createStrategy(
                "Latency Optimized (Max Edge)", 
                input, 
                input.getNumEdgeNodes(), 
                Math.max(3 - input.getNumEdgeNodes(), 1), // Minimum 1 Core replica
                COST_PER_EDGE_NODE, COST_PER_CORE_NODE, 
                LATENCY_PER_EDGE, LATENCY_PER_CORE));

        // --- Strategy 2: Cost-Optimized (Min Replicas, Focus Core) ---
        strategies.add(createStrategy(
                "Cost Optimized (Min R)", 
                input, 
                0, // No Edge replicas
                Math.min(3, coreNodesAvailable), // Minimum 3 replicas on Core
                COST_PER_EDGE_NODE, COST_PER_CORE_NODE, 
                LATENCY_PER_EDGE, LATENCY_PER_CORE));
        
        // --- Strategy 3: Balanced (Hybrid Approach) ---
        strategies.add(createStrategy(
                "Balanced R/W Mix", 
                input, 
                Math.min((int) Math.ceil(input.getNumEdgeNodes() * 0.5), 3), // Half of Edge
                Math.min((int) Math.ceil(coreNodesAvailable * 0.5), 3), // Half of Core
                COST_PER_EDGE_NODE, COST_PER_CORE_NODE, 
                LATENCY_PER_EDGE, LATENCY_PER_CORE));

        // Select the "Best" based on input priority for the detailed view
        return strategies;
    }

    private ReplicationStrategy createStrategy(String name, DrpsInput input,
                                               int edgeReplicas, int coreReplicas,
                                               double costEdge, double costCore,
                                               double latEdge, double latCore) {

        // Ensure we don't exceed node capacity
        edgeReplicas = Math.min(edgeReplicas, input.getNumEdgeNodes());
        coreReplicas = Math.min(coreReplicas, input.getNumTotalNodes() - input.getNumEdgeNodes());
        int totalReplicas = edgeReplicas + coreReplicas;
        
        // Recalculate if total replicas is insufficient (must be >= 3)
        if (totalReplicas < 3) {
            coreReplicas = Math.min(coreReplicas + (3 - totalReplicas), input.getNumTotalNodes() - input.getNumEdgeNodes());
            totalReplicas = edgeReplicas + coreReplicas;
        }

        // --- Consistency & Latency Estimation ---
        String consistency = (input.getUpdateFrequencyPerSecond() > 100) ? "Strong (Paxos/Raft)" : "Eventual";
        double baseNetworkLatency = (edgeReplicas * latEdge + coreReplicas * latCore) / totalReplicas;
        double consistencyOverhead = consistency.contains("Strong") ? 15.0 : 5.0; // Strong adds more latency
        double readWriteAdjustment = (input.getQueryFrequencyPerSecond() * 0.01) - (input.getUpdateFrequencyPerSecond() * 0.005);
        
        double estimatedLatency = baseNetworkLatency + consistencyOverhead + readWriteAdjustment;
        
        // --- Cost Estimation ---
        double estimatedCost = (edgeReplicas * costEdge) + (coreReplicas * costCore) + (input.getDataSizeGB() * 1.5);
        
        // --- Scoring (used for plotting) ---
        // Normalize for better scatter plot representation
        double costScore = estimatedCost / 100.0;
        double latencyScore = estimatedLatency;

        String rationale = "This strategy uses R=" + totalReplicas + ". Chosen distribution focuses on " + 
                           (edgeReplicas > coreReplicas ? "low read latency via Edge nodes." : "write stability via Core nodes.");


        return ReplicationStrategy.builder()
                .strategyName(name)
                .recommendedEdgeReplicas(edgeReplicas)
                .recommendedCoreReplicas(coreReplicas)
                .consistencyModel(consistency)
                .estimatedLatencyMs(estimatedLatency)
                .estimatedCostPerMonth(estimatedCost)
                .rationale(rationale)
                .costScore(costScore)
                .latencyScore(latencyScore)
                .build();
    }
}