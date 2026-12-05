package com.agriculture.irrigation.dto;
import java.math.BigDecimal;
import java.util.List;
public record PrimRequest(String startNodeId, List<NodeInput> nodes, List<ConnectionInput> connections) {
 public record NodeInput(String id, String name) {}
 public record ConnectionInput(String from, String to, BigDecimal length, BigDecimal costPerMeter, BigDecimal totalCost, String material) {}
}
